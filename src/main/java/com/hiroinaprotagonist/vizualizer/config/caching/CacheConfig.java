package com.hiroinaprotagonist.vizualizer.config.caching;


import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableCaching
public class CacheConfig {
    public static final String CALENDAR = "calendar";

}
