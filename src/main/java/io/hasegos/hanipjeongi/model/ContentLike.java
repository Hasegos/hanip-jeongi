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
 * 방문자의 추천. 콘텐츠마다 한 번만 남고, 취소하면 지운다.
 */
@Entity
@Getter
@NoArgsConstructor
@Table(name = "content_like", uniqueConstraints = @UniqueConstraint(
        name = "ux_content_like", columnNames = {"content_key", "visitor_id"}))
public class ContentLike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "content_key", nullable = false, length = 100)
    private String contentKey;

    @Column(name = "visitor_id", nullable = false, length = 36)
    private String visitorId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}