package org.fangzy.service.impl;

import org.fangzy.pojo.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserCacheService {

    @Autowired
    private  CacheManager cacheManager;

    public  User getPrincipal(Integer id) {

        //获取缓存区users
        Cache cache = cacheManager.getCache("users");
        if (cache != null) {
            Cache.ValueWrapper valueWrapper = cache.get(id);
            return (User) valueWrapper.get();
        }

        return null;
    }

    public  void savePrincipal(Integer id, User user) {

        Cache cache = cacheManager.getCache("users");
        if (cache != null) {
            cache.put(id, user);
        }
    }
}
