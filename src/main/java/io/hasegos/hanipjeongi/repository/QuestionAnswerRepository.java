package io.hasegos.hanipjeongi.repository;

import io.hasegos.hanipjeongi.model.QuestionAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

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

    /**
     * 답이 있는 문제마다 푼 방문자 수와 맞힌 방문자 수를 센다.
     *
     * @return 문제별 집계
     */
    @Query("""
            SELECT a.questionId AS questionId, COUNT(a) AS solved,
                   SUM(CASE WHEN a.correct = true THEN 1 ELSE 0 END) AS correct
            FROM QuestionAnswer a
            GROUP BY a.questionId
            """)
    List<AnswerCount> countAll();

    /**
     * 문제 하나의 집계.
     */
    interface AnswerCount {

        /**
         * 문제 id 를 돌려준다.
         *
         * @return 문제 id
         */
        String getQuestionId();

        /**
         * 푼 방문자 수를 돌려준다.
         *
         * @return 푼 사람 수
         */
        long getSolved();

        /**
         * 처음에 맞힌 방문자 수를 돌려준다.
         *
         * @return 맞힌 사람 수
         */
        long getCorrect();
    }
}