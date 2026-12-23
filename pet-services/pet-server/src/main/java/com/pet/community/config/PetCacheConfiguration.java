package com.pet.community.config;

import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;

/**
 * 明确提供可动态创建 cacheName 的 Redis CacheManager。
 * 原有 setmealCache 的 @Cacheable/@CacheEvict 注解保持不变，继续复用 Redis 缓存。
 */
@Configuration
public class PetCacheConfiguration {

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory redisConnectionFactory) {
        return RedisCacheManager.builder(redisConnectionFactory).build();
    }
}
