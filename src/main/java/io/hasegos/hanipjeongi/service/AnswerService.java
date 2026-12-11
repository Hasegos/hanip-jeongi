package io.hasegos.hanipjeongi.service;

import io.hasegos.hanipjeongi.common.exception.BadRequestException;
import io.hasegos.hanipjeongi.common.exception.NotFoundException;
import io.hasegos.hanipjeongi.dto.AnswerResult;
import io.hasegos.hanipjeongi.dto.ContentQuestion;
import io.hasegos.hanipjeongi.repository.QuestionAnswerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 고른 답을 채점해 첫 답을 남기고 전체 풀이 현황을 돌려준다.
 */
@Service
@RequiredArgsConstructor
public class AnswerService {

    private static final int MIN_SOLVED = 10;

    private final QuestionAnswerRepository questionAnswerRepository;
    private final ContentLoader contentLoader;

    /**
     * 콘텐츠의 정답으로 채점한다. 푼 사람이 10명보다 적으면 현황을 비운다.
     *
     * @param questionId 문제 id
     * @param pick       1부터 센 보기 번호
     * @param visitorId  방문자 ID
     * @return 풀이 현황
     * @throws NotFoundException   없는 문제일 때
     * @throws BadRequestException 보기 번호가 범위를 벗어날 때
     */
    @Transactional
    public AnswerResult answer(String questionId, int pick, String visitorId) {
        ContentQuestion question = contentLoader.question(questionId)
                .orElseThrow(() -> new NotFoundException("없는 문제입니다: " + questionId));
        if (pick < 1 || pick > question.choices().size()) {
            throw new BadRequestException("보기 번호가 틀립니다: " + pick);
        }
        questionAnswerRepository.insertFirstAnswer(questionId, visitorId, pick == question.answer());

        long solved = questionAnswerRepository.countByQuestionId(questionId);
        if (solved < MIN_SOLVED) {
            return new AnswerResult(null, null);
        }
        long correct = questionAnswerRepository.countByQuestionIdAndCorrectTrue(questionId);
        return new AnswerResult(solved, Math.round(correct * 100f / solved));
    }
}