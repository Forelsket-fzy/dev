package org.fangzy.cache;

import com.github.benmanes.caffeine.cache.Cache;
import org.springframework.cache.support.SimpleValueWrapper;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.concurrent.Callable;

public class TwoLevelCache implements org.springframework.cache.Cache {

    private final String name;
    private final Cache<Object, Object> caffeineCache;
    private final RedisTemplate<Object, Object> redisTemplate;

    public TwoLevelCache(String name,
                         Cache<Object, Object> caffeineCache,
                         RedisTemplate<Object, Object> redisTemplate) {
        this.name = name;
        this.caffeineCache = caffeineCache;
        this.redisTemplate = redisTemplate;
    }

    private Object getActualKey(Object key) {
        String KEY_PREFIX = "cache:";
        return KEY_PREFIX + name + ":" + key;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Object getNativeCache() {
        return this;
    }

    @Override
    public ValueWrapper get(Object key) {
        Object cacheKey = getActualKey(key);
        // 1. 一级缓存 Caffeine
        Object value = caffeineCache.getIfPresent(cacheKey);
        if (value != null) {
            System.out.println("[本地缓存] 命中 Caffeine，key=" + cacheKey);
            return new SimpleValueWrapper(value);
        }
        // 2. 二级缓存 Redis
        value = redisTemplate.opsForValue().get(cacheKey);
        if (value != null) {
            System.out.println("[远程缓存] 命中 Redis，回填 Caffeine，key=" + cacheKey);
            caffeineCache.put(cacheKey, value);
            return new SimpleValueWrapper(value);
        }
        return null;
    }

    @Override
    public void put(Object key, Object value) {
        Object cacheKey = getActualKey(key);
        System.out.println("[两级缓存] 写入，key=" + cacheKey);
        caffeineCache.put(cacheKey, value);
        redisTemplate.opsForValue().set(cacheKey, value);
    }

    @Override
    public void evict(Object key) {
        Object cacheKey = getActualKey(key);
        System.out.println("[两级缓存] 删除，key=" + cacheKey);
        caffeineCache.invalidate(cacheKey);
        redisTemplate.delete(cacheKey);
    }

    @Override
    public void clear() {
        // 仅清空 Caffeine，Redis 不清除（避免影响其他实例）
        caffeineCache.invalidateAll();
    }

    // 以下方法不会实现
    @Override
    public ValueWrapper putIfAbsent(Object key, Object value) {
        return null;
    }

    @Override
    public <T> T get(Object key, Class<T> type) {
        return null;
    }

    @Override
    public <T> T get(Object key, Callable<T> valueLoader) {
        return null;
    }
}