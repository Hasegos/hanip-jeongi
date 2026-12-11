package io.hasegos.hanipjeongi.repository;

import io.hasegos.hanipjeongi.model.QuestionAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 문제 첫 답의 저장소.
 */
public interface QuestionAnswerRepository extends JpaRepository<QuestionAnswer, Long> {

    /**
     * 방문자의 첫 답을 넣는다. 이미 푼 문제면 넣지 않는다.
     *
     * @param questionId 문제 id
     * @param visitorId  방문자 ID
     * @param correct    맞았는지
     * @return 넣은 행 수
     */
    @Modifying
    @Query(value = """
            INSERT INTO question_answer (question_id, visitor_id, correct, created_at)
            VALUES (:questionId, :visitorId, :correct, CURRENT_TIMESTAMP)
            ON CONFLICT DO NOTHING
            """, nativeQuery = true)
    int insertFirstAnswer(@Param("questionId") String questionId, @Param("visitorId") String visitorId,
                          @Param("correct") boolean correct);

    /**
     * 문제를 푼 방문자 수를 센다.
     *
     * @param questionId 문제 id
     * @return 푼 사람 수
     */
    long countByQuestionId(String questionId);

    /**
     * 처음에 맞힌 방문자 수를 센다.
     *
     * @param questionId 문제 id
     * @return 맞힌 사람 수
     */
    long countByQuestionIdAndCorrectTrue(String questionId);
}