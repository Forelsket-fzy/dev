package org.fangzy.cache;

import com.github.benmanes.caffeine.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TwoLevelCacheManager implements CacheManager {

    private final Map<String, TwoLevelCache> cacheMap = new ConcurrentHashMap<>();
    private final Cache<Object, Object> caffeineCache;
    private final RedisTemplate<Object, Object> redisTemplate;

    public TwoLevelCacheManager(Cache<Object, Object> caffeineCache,
                                RedisTemplate<Object, Object> redisTemplate) {
        this.caffeineCache = caffeineCache;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public TwoLevelCache getCache(String name) {
        return cacheMap.computeIfAbsent(name,
                n -> new TwoLevelCache(n, caffeineCache, redisTemplate));
    }

    @Override
    public Collection<String> getCacheNames() {
        return cacheMap.keySet();
    }
}