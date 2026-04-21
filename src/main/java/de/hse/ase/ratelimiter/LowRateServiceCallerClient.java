package de.hse.ase.ratelimiter;

import java.time.Duration;
import java.time.LocalTime;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;

class LowRateServiceCallerClient {

	private RateLimiter rateLimiter;

	private ExternalLowRateService externalLowRateService = new ExternalLowRateService();

	public LowRateServiceCallerClient() {
		/*
		 * Create rate limiter to allow N calls every M seconds & keep other calls
		 * waiting until maximum of X seconds.
		 */
		RateLimiterConfig config = RateLimiterConfig.custom().limitRefreshPeriod(Duration.ofMillis(5000))
				.limitForPeriod(5).timeoutDuration(Duration.ofMillis(10000)).build();

		// Create registry
		RateLimiterRegistry rateLimiterRegistry = RateLimiterRegistry.of(config);

		// Use registry
		rateLimiter = rateLimiterRegistry.rateLimiter("externalConcurrentService");
	}

	public void callService() {
		// Wrap service call in ratelimiter & call service.
		Runnable runnable = () -> externalLowRateService.serviceCallRL();
		rateLimiter.executeRunnable(runnable);
	}
}

class ExternalLowRateService {

	public void serviceCallRL() {
		try {

			// Mock processing time of 2 seconds.
			System.out.println(LocalTime.now() + " Call received = " + Thread.currentThread().getName());
			Thread.sleep(2000);
			System.out.println(LocalTime.now() + " Call processing finished = " + Thread.currentThread().getName());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
