package org.fangzy.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthoritiesCacheService {

    @Autowired
    private CacheManager cacheManager;

    public List<String> getAuthorities(Integer id) {

        //获取缓存区authorities
        Cache cache = cacheManager.getCache("authorities");
        if (cache != null) {
            Cache.ValueWrapper valueWrapper = cache.get(id);
            if (valueWrapper != null) {
                return (List<String>) valueWrapper.get();
            }
        }

        return null;
    }

    public  void saveAuthorities(Integer id, List<String> authorityStrings) {

        Cache cache = cacheManager.getCache("authorities");
        if (cache != null) {
            cache.put(id, authorityStrings);
        }
    }
    
}
