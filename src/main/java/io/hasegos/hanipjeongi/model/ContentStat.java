package io.hasegos.hanipjeongi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 콘텐츠별 조회수 · 추천수 합계. 숫자는 저장소의 upsert · UPDATE 쿼리로만 바꾼다.
 */
@Entity
@Getter
@NoArgsConstructor
@Table(name = "content_stat")
public class ContentStat {

    @Id
    @Column(name = "content_key", length = 100)
    private String contentKey;

    @Column(name = "view_count", nullable = false)
    private long viewCount;

    @Column(name = "like_count", nullable = false)
    private long likeCount;
}