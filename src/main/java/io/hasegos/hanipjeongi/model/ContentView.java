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

import java.time.LocalDate;

/**
 * 방문자의 하루 조회 기록. 같은 방문자의 하루 중복 조회를 유니크 제약으로 막는다.
 */
@Entity
@Getter
@NoArgsConstructor
@Table(name = "content_view", uniqueConstraints = @UniqueConstraint(
        name = "ux_content_view", columnNames = {"content_key", "visitor_id", "viewed_date"}))
public class ContentView {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "content_key", nullable = false, length = 100)
    private String contentKey;

    @Column(name = "visitor_id", nullable = false, length = 36)
    private String visitorId;

    @Column(name = "viewed_date", nullable = false)
    private LocalDate viewedDate;
}