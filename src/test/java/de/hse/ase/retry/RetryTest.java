package de.hse.ase.retry;

import org.junit.Test;

import de.hse.ase.BadProcessingException;
import io.github.resilience4j.core.IntervalFunction;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;

public class RetryTest {
    
	@Test
    public void test() {

		// Function for exponential backoff: waitingTime = initialTime * multiplier ^ #ofFaults
		IntervalFunction intFn = IntervalFunction.ofExponentialBackoff(1000, 2);

		// Retry configuration
        RetryConfig config = RetryConfig.custom().maxAttempts(5)
				//.waitDuration(Duration.ofMillis(1000)) // not needed if interval function is used
				.retryOnResult(response -> response.equals("FAILURE"))
				.retryOnException(e -> e instanceof BadProcessingException)
				.intervalFunction(intFn) // exponential backoff
				.build();
 
		// Create a RetryRegistry with a custom global configuration
		RetryRegistry registry = RetryRegistry.of(config);
 
		// Get or create a Retry from the registry -
		Retry retry = registry.retry("retryService");
 
		MyService service = new MyService();
 
		// Make some calls
		for (int i = 0; i < 10; i++) {
			System.out.println(">> Call count = " + (i + 1));
			try {
				String finalResult = retry.executeSupplier(() -> service.serviceCall());
				System.out.println("\tFinal Result = " + finalResult);
			} catch (Exception e) {
				e.printStackTrace();
			}

			// Print some metrics
			System.out.println("Failed with Retry: " + retry.getMetrics().getNumberOfFailedCallsWithRetryAttempt());
			System.out.println("Failed without Retry: " + retry.getMetrics().getNumberOfFailedCallsWithoutRetryAttempt());
			System.out.println("Success with Retry: " + retry.getMetrics().getNumberOfSuccessfulCallsWithRetryAttempt());
			System.out.println("Success without Retry: " + retry.getMetrics().getNumberOfSuccessfulCallsWithoutRetryAttempt());
			System.out.println("Total calls: " + retry.getMetrics().getNumberOfTotalCalls());
		}
    }
}
