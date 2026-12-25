package com.halouani.weather;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/** Apart from the main class, so that the small tests can start without a cache. */
@Configuration
@EnableCaching
class CacheConfiguration {
}
