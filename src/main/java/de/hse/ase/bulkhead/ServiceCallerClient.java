package de.hse.ase.bulkhead;

import java.time.Duration;
import java.time.LocalTime;

import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadConfig;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
/**
 * Do not burden service with calls more than it can consume at a time. 
 * If call load is greater than service’s consumption at that time, then 
 * keep calls waiting for reasonable time until existing concurrent calls 
 * can finish & they can get turn. Otherwise just timeout the calls & go 
 * for alternate recovery path. This will avoid overloading of service & 
 * also give a graceful way to provide alternate recovery under heavy load.
 */
class ServiceCallerClient {
 
	private Bulkhead bulkhead;
 
	private ExternalConcurrentService externalConcurrentService = new ExternalConcurrentService();
 
	public ServiceCallerClient() {
		/*
		 * Create bulk head of N max concurrent calls with M seconds wait time for
		 * entering bulkhead
		 */
		BulkheadConfig config = BulkheadConfig.custom().maxConcurrentCalls(5).maxWaitDuration(Duration.ofMillis(5000))
				.build();
		BulkheadRegistry registry = BulkheadRegistry.of(config);
 
		bulkhead = registry.bulkhead("externalConcurrentService");
	}
 
	public void callService() {
		// Wrap service call in bulkhead & call service.
		//System.out.println("call service");
		Runnable runnable = () -> externalConcurrentService.serviceCallBH();
		bulkhead.executeRunnable(runnable);
	}
}
 
class ExternalConcurrentService {
 
	public void serviceCallBH() {
		try {
 
			// Mock processing time of 2 seconds.
			System.out.println(LocalTime.now() + " Service call received = " + Thread.currentThread().getName());
			Thread.sleep(2000);
			System.out.println(LocalTime.now() + " Call processing finished = " + Thread.currentThread().getName());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}