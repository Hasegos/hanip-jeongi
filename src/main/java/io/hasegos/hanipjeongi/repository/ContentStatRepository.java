package io.hasegos.hanipjeongi.repository;

import io.hasegos.hanipjeongi.model.ContentStat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 조회수 · 추천수 합계의 저장소. 행이 없는 콘텐츠는 증가 쿼리가 만든다.
 */
public interface ContentStatRepository extends JpaRepository<ContentStat, String> {

    /**
     * 조회수를 1 올린다. 행이 없으면 1로 만든다.
     *
     * @param contentKey 콘텐츠 키
     */
    @Modifying(clearAutomatically = true)
    @Query(value = """
            INSERT INTO content_stat (content_key, view_count, like_count)
            VALUES (:contentKey, 1, 0)
            ON CONFLICT (content_key) DO UPDATE
            SET view_count = content_stat.view_count + 1
            """, nativeQuery = true)
    void incrementViewCount(@Param("contentKey") String contentKey);

    /**
     * 추천수를 1 올린다. 행이 없으면 1로 만든다.
     *
     * @param contentKey 콘텐츠 키
     */
    @Modifying(clearAutomatically = true)
    @Query(value = """
            INSERT INTO content_stat (content_key, view_count, like_count)
            VALUES (:contentKey, 0, 1)
            ON CONFLICT (content_key) DO UPDATE
            SET like_count = content_stat.like_count + 1
            """, nativeQuery = true)
    void incrementLikeCount(@Param("contentKey") String contentKey);

    /**
     * 추천수를 1 내린다. 0 아래로는 내려가지 않는다.
     *
     * @param contentKey 콘텐츠 키
     */
    @Modifying(clearAutomatically = true)
    @Query("UPDATE ContentStat s SET s.likeCount = s.likeCount - 1 WHERE s.contentKey = :contentKey AND s.likeCount > 0")
    void decrementLikeCount(@Param("contentKey") String contentKey);
}