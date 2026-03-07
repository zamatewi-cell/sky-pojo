package com.sky.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.Collection;
import java.util.concurrent.TimeUnit;

/**
 * Redis工具类
 */
@Component
@Slf4j
public class RedisUtil {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 设置缓存
     */
    public void set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
        } catch (RuntimeException ex) {
            log.warn("Redis set failed, key={}: {}", key, ex.getMessage());
        }
    }

    /**
     * 设置缓存并设置过期时间
     */
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
        } catch (RuntimeException ex) {
            log.warn("Redis set with ttl failed, key={}: {}", key, ex.getMessage());
        }
    }

    /**
     * 获取缓存
     */
    public Object get(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (RuntimeException ex) {
            log.warn("Redis get failed, key={}: {}", key, ex.getMessage());
            return null;
        }
    }

    /**
     * 删除缓存
     */
    public Boolean delete(String key) {
        try {
            return redisTemplate.delete(key);
        } catch (RuntimeException ex) {
            log.warn("Redis delete failed, key={}: {}", key, ex.getMessage());
            return false;
        }
    }

    /**
     * 批量删除缓存
     */
    public Long delete(Collection<String> keys) {
        try {
            return redisTemplate.delete(keys);
        } catch (RuntimeException ex) {
            log.warn("Redis batch delete failed, keys size={}: {}", keys == null ? 0 : keys.size(), ex.getMessage());
            return 0L;
        }
    }

    /**
     * 判断key是否存在
     */
    public Boolean hasKey(String key) {
        try {
            return redisTemplate.hasKey(key);
        } catch (RuntimeException ex) {
            log.warn("Redis hasKey failed, key={}: {}", key, ex.getMessage());
            return false;
        }
    }

    /**
     * 设置过期时间
     */
    public Boolean expire(String key, long timeout, TimeUnit unit) {
        try {
            return redisTemplate.expire(key, timeout, unit);
        } catch (RuntimeException ex) {
            log.warn("Redis expire failed, key={}: {}", key, ex.getMessage());
            return false;
        }
    }

    /**
     * 获取过期时间
     */
    public Long getExpire(String key, TimeUnit unit) {
        try {
            return redisTemplate.getExpire(key, unit);
        } catch (RuntimeException ex) {
            log.warn("Redis getExpire failed, key={}: {}", key, ex.getMessage());
            return -1L;
        }
    }

    /**
     * 自增
     */
    public Long increment(String key, long delta) {
        try {
            return redisTemplate.opsForValue().increment(key, delta);
        } catch (RuntimeException ex) {
            log.warn("Redis increment failed, key={}: {}", key, ex.getMessage());
            return 0L;
        }
    }

    /**
     * 自减
     */
    public Long decrement(String key, long delta) {
        try {
            return redisTemplate.opsForValue().decrement(key, delta);
        } catch (RuntimeException ex) {
            log.warn("Redis decrement failed, key={}: {}", key, ex.getMessage());
            return 0L;
        }
    }

    /**
     * Hash设置
     */
    public void hSet(String key, String hashKey, Object value) {
        try {
            redisTemplate.opsForHash().put(key, hashKey, value);
        } catch (RuntimeException ex) {
            log.warn("Redis hSet failed, key={}, hashKey={}: {}", key, hashKey, ex.getMessage());
        }
    }

    /**
     * Hash获取
     */
    public Object hGet(String key, String hashKey) {
        try {
            return redisTemplate.opsForHash().get(key, hashKey);
        } catch (RuntimeException ex) {
            log.warn("Redis hGet failed, key={}, hashKey={}: {}", key, hashKey, ex.getMessage());
            return null;
        }
    }

    /**
     * Hash删除
     */
    public Long hDelete(String key, Object... hashKeys) {
        try {
            return redisTemplate.opsForHash().delete(key, hashKeys);
        } catch (RuntimeException ex) {
            log.warn("Redis hDelete failed, key={}: {}", key, ex.getMessage());
            return 0L;
        }
    }

    /**
     * 获取匹配的所有key
     */
    public Collection<String> keys(String pattern) {
        try {
            Collection<String> keys = redisTemplate.keys(pattern);
            return keys == null ? Collections.emptyList() : keys;
        } catch (RuntimeException ex) {
            log.warn("Redis keys failed, pattern={}: {}", pattern, ex.getMessage());
            return Collections.emptyList();
        }
    }
}
