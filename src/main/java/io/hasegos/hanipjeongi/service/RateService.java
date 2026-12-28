package io.hasegos.hanipjeongi.service;

import io.hasegos.hanipjeongi.dto.ContentQuestion;
import io.hasegos.hanipjeongi.dto.ContentQuiz;
import io.hasegos.hanipjeongi.dto.ContentTopic;
import io.hasegos.hanipjeongi.dto.QuestionRate;
import io.hasegos.hanipjeongi.dto.TopicRate;
import io.hasegos.hanipjeongi.repository.QuestionAnswerRepository;
import io.hasegos.hanipjeongi.repository.QuestionAnswerRepository.AnswerCount;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 방문자의 첫 답을 모아 문제와 이론의 정답률을 계산한다. 집계는 10분 동안 메모리에 두고,
 * DB 를 쓸 수 없으면 마지막 집계를 쓴다.
 */
@Service
@RequiredArgsConstructor
public class RateService {

    private static final long CACHE_MILLIS = 600_000;

    private final QuestionAnswerRepository questionAnswerRepository;
    private final ContentLoader contentLoader;
    private final DbGuard dbGuard;

    private volatile Counts cached = new Counts(Map.of(), 0);

    /**
     * 유형 문제와 모의고사 문제의 정답률을 돌려준다.
     *
     * @return 문제 id 별 정답률. 푼 사람이 적은 문제는 뺀다
     */
    public Map<String, QuestionRate> questionRates() {
        Set<String> known = questionIds().values().stream().flatMap(List::stream).collect(Collectors.toSet());
        return counts().entrySet().stream()
                .filter(entry -> entry.getValue().solved() >= AnswerService.MIN_SOLVED)
                .filter(entry -> known.contains(entry.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey,
                        entry -> new QuestionRate(entry.getValue().solved(), entry.getValue().rate())));
    }

    /**
     * 이론마다 딸린 문제와 정답률을 돌려준다.
     *
     * @return 과목 · 개념 순의 이론 목록
     */
    public List<TopicRate> topicRates() {
        Map<String, Count> counts = counts();
        Map<String, List<String>> ids = questionIds();
        return contentLoader.topics().stream().map(topic -> {
            List<String> own = ids.getOrDefault(ContentTopic.key(topic.subject(), topic.concept()), List.of());
            Count sum = own.stream().map(id -> counts.getOrDefault(id, Count.NONE)).reduce(Count.NONE, Count::plus);
            boolean enough = sum.solved() >= AnswerService.MIN_SOLVED;
            return new TopicRate(topic.path(), topic.title(), contentLoader.certs(topic), own,
                    enough ? sum.solved() : null, enough ? sum.rate() : null);
        }).toList();
    }

    /**
     * 유형 문제와 모의고사 문제를 이론별로 모은다.
     *
     * @return {@code 과목/개념} 별 문제 id
     */
    private Map<String, List<String>> questionIds() {
        Map<String, List<String>> ids = new HashMap<>();
        for (ContentQuiz quiz : contentLoader.quizzes()) {
            ids.computeIfAbsent(ContentTopic.key(quiz.subject(), quiz.concept()), key -> new ArrayList<>())
                    .addAll(quiz.questions().stream().map(ContentQuestion::id).toList());
        }
        contentLoader.mockNumbers().stream()
                .flatMap(n -> contentLoader.mock(n).orElseThrow().sections().stream())
                .forEach(section -> section.questions().forEach(question ->
                        ids.computeIfAbsent(ContentTopic.key(section.subject(), question.concept()),
                                key -> new ArrayList<>()).add(question.id())));
        return ids;
    }

    /**
     * 문제별 집계를 돌려준다. 10분이 지났으면 DB 에서 다시 센다.
     *
     * @return 문제 id 별 집계
     */
    private Map<String, Count> counts() {
        long now = System.currentTimeMillis();
        if (now >= cached.expiresAt()) {
            cached = dbGuard.call(() -> new Counts(questionAnswerRepository.countAll().stream()
                    .collect(Collectors.toMap(AnswerCount::getQuestionId,
                            row -> new Count(row.getSolved(), row.getCorrect()))), now + CACHE_MILLIS), cached);
        }
        return cached.byQuestion();
    }

    /**
     * 메모리에 두는 집계.
     *
     * @param byQuestion 문제 id 별 집계
     * @param expiresAt  다시 셀 시각(밀리초)
     */
    private record Counts(Map<String, Count> byQuestion, long expiresAt) {
    }

    /**
     * 푼 사람 수와 맞힌 사람 수.
     *
     * @param solved  푼 사람 수
     * @param correct 맞힌 사람 수
     */
    private record Count(long solved, long correct) {

        private static final Count NONE = new Count(0, 0);

        /**
         * 두 집계를 더한다.
         *
         * @param other 더할 집계
         * @return 더한 집계
         */
        private Count plus(Count other) {
            return new Count(solved + other.solved, correct + other.correct);
        }

        /**
         * 정답률을 계산한다.
         *
         * @return 정답률(%)
         */
        private int rate() {
            return Math.round(correct * 100f / solved);
        }
    }
}