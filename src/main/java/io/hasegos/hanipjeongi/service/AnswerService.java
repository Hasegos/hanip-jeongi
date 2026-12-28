package io.hasegos.hanipjeongi.service;

import io.hasegos.hanipjeongi.common.exception.BadRequestException;
import io.hasegos.hanipjeongi.common.exception.NotFoundException;
import io.hasegos.hanipjeongi.dto.AnswerResult;
import io.hasegos.hanipjeongi.dto.ContentMock;
import io.hasegos.hanipjeongi.dto.ContentQuestion;
import io.hasegos.hanipjeongi.repository.QuestionAnswerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * 문제와 모의고사에서 고른 답을 채점해 첫 답을 남기고 전체 풀이 현황을 돌려준다.
 */
@Service
@RequiredArgsConstructor
public class AnswerService {

    static final int MIN_SOLVED = 10;

    private final QuestionAnswerRepository questionAnswerRepository;
    private final ContentLoader contentLoader;

    /**
     * 정답으로 채점하고 풀이 현황을 돌려준다.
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

    /**
     * 제출한 모의고사 답안을 채점해 문제마다 첫 답을 남긴다. 그 회차에 없는 문제와 범위를 벗어난 보기 번호는 건너뛴다.
     *
     * @param n         회차
     * @param picks     문제 id 와 1부터 센 보기 번호
     * @param visitorId 방문자 ID
     * @throws NotFoundException 없는 회차일 때
     */
    @Transactional
    public void answerMock(int n, Map<String, Integer> picks, String visitorId) {
        ContentMock mock = contentLoader.mock(n)
                .orElseThrow(() -> new NotFoundException("없는 모의고사입니다: " + n));
        mock.sections().stream().flatMap(section -> section.questions().stream()).forEach(question -> {
            Integer pick = picks.get(question.id());
            if (pick != null && pick >= 1 && pick <= question.choices().size()) {
                questionAnswerRepository.insertFirstAnswer(question.id(), visitorId, pick == question.answer());
            }
        });
    }
}