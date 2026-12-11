package io.hasegos.hanipjeongi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 방문자가 문제를 처음 풀었을 때의 맞음 · 틀림.
 */
@Entity
@Getter
@NoArgsConstructor
@Table(name = "question_answer", uniqueConstraints = @UniqueConstraint(
        name = "ux_question_answer", columnNames = {"question_id", "visitor_id"}))
public class QuestionAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "question_id", nullable = false, length = 100)
    private String questionId;

    @Column(name = "visitor_id", nullable = false, length = 36)
    private String visitorId;

    @Column(name = "correct", nullable = false)
    private boolean correct;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}