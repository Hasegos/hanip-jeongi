package io.hasegos.hanipjeongi.repository;

import io.hasegos.hanipjeongi.model.ContentView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 하루 조회 기록의 저장소.
 */
public interface ContentViewRepository extends JpaRepository<ContentView, Long> {

    /**
     * 오늘 이 방문자의 조회 기록이 없을 때만 넣는다.
     *
     * @param contentKey 콘텐츠 키
     * @param visitorId  방문자 ID
     * @return 넣었으면 1, 이미 있으면 0
     */
    @Modifying
    @Query(value = """
            INSERT INTO content_view (content_key, visitor_id, viewed_date)
            VALUES (:contentKey, :visitorId, CURRENT_DATE)
            ON CONFLICT DO NOTHING
            """, nativeQuery = true)
    int recordViewIfNew(@Param("contentKey") String contentKey, @Param("visitorId") String visitorId);
}