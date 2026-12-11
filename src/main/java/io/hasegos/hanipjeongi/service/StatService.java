package io.hasegos.hanipjeongi.service;

import io.hasegos.hanipjeongi.common.exception.NotFoundException;
import io.hasegos.hanipjeongi.common.util.BotDetector;
import io.hasegos.hanipjeongi.dto.ContentQuestion;
import io.hasegos.hanipjeongi.dto.LikeResult;
import io.hasegos.hanipjeongi.model.ContentLike;
import io.hasegos.hanipjeongi.model.ContentStat;
import io.hasegos.hanipjeongi.repository.ContentLikeRepository;
import io.hasegos.hanipjeongi.repository.ContentStatRepository;
import io.hasegos.hanipjeongi.repository.ContentViewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 이론 페이지의 조회수와 이론 페이지 · 문제의 추천을 다룬다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatService {

    private static final int VIEW_RETENTION_DAYS = 30;

    private final ContentStatRepository contentStatRepository;
    private final ContentViewRepository contentViewRepository;
    private final ContentLikeRepository contentLikeRepository;
    private final ContentLoader contentLoader;

    /**
     * 조회를 기록하고 조회수를 돌려준다. 봇과 오늘 이미 본 방문자는 세지 않는다.
     *
     * @param subject   과목 주소
     * @param concept   개념 이름
     * @param visitorId 방문자 ID
     * @param userAgent User-Agent 헤더 값
     * @return 조회수
     */
    @Transactional
    public long recordView(String subject, String concept, String visitorId, String userAgent) {
        String key = topicKey(subject, concept);
        if (!BotDetector.isBot(userAgent) && contentViewRepository.recordViewIfNew(key, visitorId) > 0) {
            contentStatRepository.incrementViewCount(key);
            log.info("조회수 증가 - {}", key);
        }
        return contentStatRepository.findById(key).map(ContentStat::getViewCount).orElse(0L);
    }

    /**
     * 이론 페이지의 추천 상태를 돌려준다.
     *
     * @param subject   과목 주소
     * @param concept   개념 이름
     * @param visitorId 방문자 ID
     * @return 추천 상태
     */
    @Transactional(readOnly = true)
    public LikeResult topicLike(String subject, String concept, String visitorId) {
        String key = topicKey(subject, concept);
        return likes(List.of(key), visitorId).get(key);
    }

    /**
     * 문제마다의 추천 상태를 돌려준다.
     *
     * @param questions 문제 목록
     * @param visitorId 방문자 ID
     * @return 문제 id 별 추천 상태
     */
    @Transactional(readOnly = true)
    public Map<String, LikeResult> questionLikes(List<ContentQuestion> questions, String visitorId) {
        Map<String, LikeResult> byKey = likes(
                questions.stream().map(question -> questionKey(question.id())).toList(), visitorId);
        return questions.stream().collect(Collectors.toMap(
                ContentQuestion::id, question -> byKey.get(questionKey(question.id()))));
    }

    /**
     * 이론 페이지의 추천을 켜거나 끈다.
     *
     * @param subject   과목 주소
     * @param concept   개념 이름
     * @param visitorId 방문자 ID
     * @return 바뀐 추천 상태
     * @throws NotFoundException 없는 개념일 때
     */
    @Transactional
    public LikeResult toggleTopicLike(String subject, String concept, String visitorId) {
        contentLoader.quiz(subject, concept)
                .orElseThrow(() -> new NotFoundException("없는 개념입니다: " + subject + "/" + concept));
        return toggle(topicKey(subject, concept), visitorId);
    }

    /**
     * 문제의 추천을 켜거나 끈다.
     *
     * @param questionId 문제 id
     * @param visitorId  방문자 ID
     * @return 바뀐 추천 상태
     * @throws NotFoundException 없는 문제일 때
     */
    @Transactional
    public LikeResult toggleQuestionLike(String questionId, String visitorId) {
        contentLoader.question(questionId)
                .orElseThrow(() -> new NotFoundException("없는 문제입니다: " + questionId));
        return toggle(questionKey(questionId), visitorId);
    }

    /**
     * 30일이 지난 조회 기록을 지운다. 기동 1분 뒤와 그 뒤 하루마다 돈다.
     * 이 기록은 같은 날 중복을 막는 데만 쓰고, 조회수 합계는 남는다.
     */
    @Scheduled(initialDelay = 1, fixedDelay = 24 * 60, timeUnit = TimeUnit.MINUTES)
    @Transactional
    public void purgeOldViews() {
        int deleted = contentViewRepository.deleteViewedBefore(LocalDate.now().minusDays(VIEW_RETENTION_DAYS));
        if (deleted > 0) {
            log.info("지난 조회 기록 삭제 - {}건", deleted);
        }
    }

    /**
     * 지우기를 먼저 해 보고 지운 행이 없을 때만 넣는다. 동시에 눌러도 추천 행은 하나다.
     *
     * @param key       콘텐츠 키
     * @param visitorId 방문자 ID
     * @return 바뀐 추천 상태
     */
    private LikeResult toggle(String key, String visitorId) {
        boolean liked = contentLikeRepository.deleteLike(key, visitorId) == 0;
        if (!liked) {
            contentStatRepository.decrementLikeCount(key);
        } else if (contentLikeRepository.insertLike(key, visitorId) > 0) {
            contentStatRepository.incrementLikeCount(key);
        }
        log.info("추천 {} - {}", liked ? "등록" : "취소", key);
        long count = contentStatRepository.findAllById(List.of(key)).stream()
                .mapToLong(ContentStat::getLikeCount)
                .sum();
        return new LikeResult(liked, count);
    }

    /**
     * 콘텐츠마다의 추천 상태를 한 번에 읽는다.
     *
     * @param keys      콘텐츠 키 목록
     * @param visitorId 방문자 ID
     * @return 콘텐츠 키 별 추천 상태
     */
    private Map<String, LikeResult> likes(List<String> keys, String visitorId) {
        Map<String, Long> counts = contentStatRepository.findAllById(keys).stream()
                .collect(Collectors.toMap(ContentStat::getContentKey, ContentStat::getLikeCount));
        Set<String> liked = contentLikeRepository.findByVisitorIdAndContentKeyIn(visitorId, keys).stream()
                .map(ContentLike::getContentKey)
                .collect(Collectors.toSet());
        return keys.stream().collect(Collectors.toMap(
                Function.identity(), key -> new LikeResult(liked.contains(key), counts.getOrDefault(key, 0L))));
    }

    /**
     * 이론 페이지의 콘텐츠 키를 만든다.
     *
     * @param subject 과목 주소
     * @param concept 개념 이름
     * @return 콘텐츠 키
     */
    private static String topicKey(String subject, String concept) {
        return "topic:" + subject + "/" + concept;
    }

    /**
     * 문제의 콘텐츠 키를 만든다.
     *
     * @param questionId 문제 id
     * @return 콘텐츠 키
     */
    private static String questionKey(String questionId) {
        return "question:" + questionId;
    }
}