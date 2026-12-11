package io.hasegos.hanipjeongi.repository;

import io.hasegos.hanipjeongi.model.ContentLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

/**
 * 추천의 저장소.
 */
public interface ContentLikeRepository extends JpaRepository<ContentLike, Long> {

    /**
     * 주어진 콘텐츠 가운데 방문자가 추천한 것을 찾는다.
     *
     * @param visitorId   방문자 ID
     * @param contentKeys 콘텐츠 키 목록
     * @return 추천 기록
     */
    List<ContentLike> findByVisitorIdAndContentKeyIn(String visitorId, Collection<String> contentKeys);

    /**
     * 방문자의 추천을 지운다.
     *
     * @param contentKey 콘텐츠 키
     * @param visitorId  방문자 ID
     * @return 지운 행 수
     */
    @Modifying
    @Query(value = "DELETE FROM content_like WHERE content_key = :contentKey AND visitor_id = :visitorId",
            nativeQuery = true)
    int deleteLike(@Param("contentKey") String contentKey, @Param("visitorId") String visitorId);

    /**
     * 방문자의 추천을 넣는다. 이미 있으면 넣지 않는다.
     *
     * @param contentKey 콘텐츠 키
     * @param visitorId  방문자 ID
     * @return 넣은 행 수
     */
    @Modifying
    @Query(value = """
            INSERT INTO content_like (content_key, visitor_id, created_at)
            VALUES (:contentKey, :visitorId, CURRENT_TIMESTAMP)
            ON CONFLICT DO NOTHING
            """, nativeQuery = true)
    int insertLike(@Param("contentKey") String contentKey, @Param("visitorId") String visitorId);
}