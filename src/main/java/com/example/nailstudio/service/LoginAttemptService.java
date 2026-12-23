package com.example.nailstudio.service;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 简单的登录失败次数限制（内存版，单机够用）：
 * 同一个手机号在 LOCK_WINDOW 时间内连续失败 MAX_FAILURES 次，就暂时锁定。
 */
@Service
public class LoginAttemptService {

    /** 最多连续失败次数 */
    private static final int MAX_FAILURES = 5;
    /** 锁定/计数窗口（分钟） */
    private static final long LOCK_MINUTES = 15;

    private static class Entry {
        int failures;
        Instant lockedUntil;
        Instant lastFail;
    }

    private final Map<String, Entry> attempts = new ConcurrentHashMap<>();

    /**
     * 检查该手机号是否被锁定；被锁定时返回剩余的秒数（>0），否则 0。
     */
    public long lockedSeconds(String phone) {
        Entry e = attempts.get(phone);
        if (e == null || e.lockedUntil == null) return 0;
        long left = e.lockedUntil.getEpochSecond() - Instant.now().getEpochSecond();
        if (left <= 0) {
            attempts.remove(phone);
            return 0;
        }
        return left;
    }

    /**
     * 登录失败一次；达到上限则锁定 LOCK_MINUTES 分钟。
     */
    public void recordFailure(String phone) {
        Entry e = attempts.computeIfAbsent(phone, k -> new Entry());
        synchronized (e) {
            Instant now = Instant.now();
            if (e.lastFail == null
                    || now.isAfter(e.lastFail.plusSeconds(LOCK_MINUTES * 60))) {
                e.failures = 0;
            }
            e.failures++;
            e.lastFail = now;
            if (e.failures >= MAX_FAILURES) {
                e.lockedUntil = now.plusSeconds(LOCK_MINUTES * 60);
            }
        }
    }

    /**
     * 登录成功后清空失败记录。
     */
    public void reset(String phone) {
        attempts.remove(phone);
    }
}
