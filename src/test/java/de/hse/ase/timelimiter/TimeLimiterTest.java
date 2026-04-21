package de.hse.ase.timelimiter;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import org.junit.Test;

import io.github.resilience4j.timelimiter.TimeLimiter;

public class TimeLimiterTest {
    
	@Test
	public void test() {

		// A myService.serviceCall() method, which takes too long
		MyService myService = new MyService();

		// Create a TimeLimiter
		TimeLimiter timeLimiter = TimeLimiter.of(Duration.ofSeconds(5));

		// Call the service
		try {
			Object resObj = timeLimiter.executeFutureSupplier(() -> CompletableFuture.supplyAsync(
				() -> myService.serviceCall(3)));
			System.out.println(resObj);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
