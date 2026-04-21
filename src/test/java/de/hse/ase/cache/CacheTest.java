package de.hse.ase.cache;


import java.time.Duration;

import javax.cache.Caching;
import javax.cache.spi.CachingProvider;
import io.github.resilience4j.cache.Cache;

import org.ehcache.config.builders.ExpiryPolicyBuilder;
import org.ehcache.jsr107.Eh107Configuration;
import org.junit.Test;

public class CacheTest {

    // Create R4J cache that wraps EhCache
    public static Cache<String, String> createResilience4jCache() {
        CachingProvider cachingProvider = Caching.getCachingProvider();
        javax.cache.CacheManager cacheManager = cachingProvider.getCacheManager();

        javax.cache.Cache<String, String> jcache =
                cacheManager.createCache("booksCache",
                        Eh107Configuration.fromEhcacheCacheConfiguration(
                                org.ehcache.config.builders.CacheConfigurationBuilder
                                        .newCacheConfigurationBuilder(
                                                String.class, String.class,
                                                org.ehcache.config.builders.ResourcePoolsBuilder.heap(100)
                                        )
                                        .withExpiry(ExpiryPolicyBuilder.timeToLiveExpiration(Duration.ofSeconds(2)))
                                        .build()
                        )
                );

        // Wrap the EhCache
        return Cache.of(jcache);
    }

	@Test
    public void test() {

        // Create R4J cache based on EhCache
        Cache<String, String> cache = createResilience4jCache();
        MyService myService = new MyService();

        // Decorate service call with the cache
        java.util.function.Function<String, String> cachedSupplier =
                Cache.decorateSupplier(cache, myService::serviceCall);

        // make some service calls
        System.out.println(cachedSupplier.apply("1")); // Backend
        waitN(1000);
        System.out.println(cachedSupplier.apply("1")); // Cache
        waitN(2000);
        System.out.println(cachedSupplier.apply("1")); // Backend
    }

    private void waitN(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

}
