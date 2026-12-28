package io.hasegos.hanipjeongi.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionException;

import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

/**
 * DB 가 끊겨도 글과 문제를 보여 주게 통계 작업의 실패를 막는다. 한 번 실패하면 30초 동안 DB 를 건너뛰고,
 * 그 뒤 요청 하나만 다시 시도한다.
 */
@Slf4j
@Component
public class DbGuard {

    private static final long RETRY_MILLIS = 30_000;

    private final AtomicLong retryAt = new AtomicLong();

    /**
     * DB 작업을 하고, DB 를 쓸 수 없으면 대신할 값을 돌려준다. 없는 콘텐츠 같은 다른 예외는 그대로 던진다.
     *
     * @param work     DB 작업
     * @param fallback DB 를 쓸 수 없을 때 돌려줄 값
     * @param <T>      결과 형식
     * @return 작업 결과 또는 대신할 값
     */
    public <T> T call(Supplier<T> work, T fallback) {
        long blocked = retryAt.get();
        long now = System.currentTimeMillis();
        if (blocked != 0 && (now < blocked || !retryAt.compareAndSet(blocked, now + RETRY_MILLIS))) {
            return fallback;
        }
        try {
            T result = work.get();
            if (blocked != 0) {
                retryAt.set(0);
                log.info("DB 연결 복구 - 통계를 다시 집계합니다");
            }
            return result;
        } catch (DataAccessException | TransactionException e) {
            retryAt.set(System.currentTimeMillis() + RETRY_MILLIS);
            log.error("DB 를 쓸 수 없어 통계를 건너뜁니다", e);
            return fallback;
        }
    }
}