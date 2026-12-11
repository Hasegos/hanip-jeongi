package io.hasegos.hanipjeongi.service;

import io.hasegos.hanipjeongi.common.exception.NotFoundException;
import io.hasegos.hanipjeongi.dto.ContentQuestion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 문제를 화면에 낼 값으로 고른다.
 */
@Service
@RequiredArgsConstructor
public class QuizService {

    private static final String HERO_QUESTION_ID = "tf-ratio-v1";

    private final ContentLoader contentLoader;

    /**
     * 개념의 문제 목록을 돌려준다.
     *
     * @param subject 과목 주소
     * @param concept 개념 이름
     * @return 문제 목록
     * @throws NotFoundException 문제 파일이 없을 때
     */
    public List<ContentQuestion> questions(String subject, String concept) {
        return contentLoader.quiz(subject, concept)
                .orElseThrow(() -> new NotFoundException("문제가 없습니다: " + subject + "/" + concept))
                .questions();
    }

    /**
     * 홈 첫 화면에 낼 문제를 돌려준다.
     *
     * @return 문제
     * @throws NotFoundException 문제가 없을 때
     */
    public ContentQuestion heroQuestion() {
        return questions("machines", "transformer").stream()
                .filter(question -> question.id().equals(HERO_QUESTION_ID))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("첫 화면 문제가 없습니다: " + HERO_QUESTION_ID));
    }
}