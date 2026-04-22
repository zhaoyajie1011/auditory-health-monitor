package com.xzhk.framework.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * 缓存配置（单机本地缓存，已移除 Redis）
 */
@Configuration
@EnableCaching
public class RedisConfig
{
}
