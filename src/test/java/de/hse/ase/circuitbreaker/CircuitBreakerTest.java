package de.hse.ase.circuitbreaker;

import java.time.Duration;

import org.junit.Test;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;

public class CircuitBreakerTest {
    
    // Circuit breaker with default config
    @Test
    public void testCircuitBreakerDefault() {
        MyService mys = new MyService();
        CircuitBreakerRegistry cbRegistry = CircuitBreakerRegistry.ofDefaults();
        CircuitBreaker cb = cbRegistry.circuitBreaker("cb");

        for (int i = 0; i < 250; i++) {
            System.out.println("run: " + (i + 1));
            try {
                Thread.sleep(500);
                cb.executeSupplier(() -> mys.callServiceCB());
            } catch (Exception e) {
                System.out.println("\nEXCEPTION: " + e.getLocalizedMessage());
            } finally {
                // print some metrics
                System.out.println("Successful call count: " + cb.getMetrics().getNumberOfSuccessfulCalls()
                + " | Failed call count: " + cb.getMetrics().getNumberOfFailedCalls()
                + " | Failure rate %: " + cb.getMetrics().getFailureRate()
                + " | State: " + cb.getState());
            }
            
        }
    }

    /*
    * Circuit breaker with default configurations. Below are defaults.
    * 
    * DEFAULT_SLIDING_WINDOW_TYPE = SlidingWindowType.COUNT_BASED; --> State change
    * will happen based on count of failed calls.
    * 
    * DEFAULT_RECORD_EXCEPTION_PREDICATE --> All exception recorded as failures
    * 
    * DEFAULT_MINIMUM_NUMBER_OF_CALLS = 100 DEFAULT_SLIDING_WINDOW_SIZE = 100; -->
    * Minimum number of calls to record before decision to open.
    * 
    * DEFAULT_FAILURE_RATE_THRESHOLD = 50% --> Out of recorded calls, if 50% calls
    * are failure, then open circuit breaker
    * 
    * DEFAULT_WAIT_DURATION_IN_OPEN_STATE = 60 Seconds --> Wait this much time in
    * open state before moving to half open.
    * 
    * DEFAULT_PERMITTED_CALLS_IN_HALF_OPEN_STATE = 10 --> COunt these many calls in
    * half open to decide if circuit breaker can be completely open. *
    * 
    * 
    */
    @Test
    public void testCircuitBreakerConfig() {
        MyService mys = new MyService();
        CircuitBreakerConfig cbConfig = CircuitBreakerConfig.custom()
            .maxWaitDurationInHalfOpenState(Duration.ofSeconds(10))
            .minimumNumberOfCalls(10)
            .waitDurationInOpenState(Duration.ofSeconds(15))
            .failureRateThreshold(25)
            .build();
        CircuitBreakerRegistry cbRegistry = CircuitBreakerRegistry.of(cbConfig);
        CircuitBreaker cb = cbRegistry.circuitBreaker("cb");

        for (int i = 0; i < 160; i++) {
            System.out.println("run: " + (i + 1));
            try {
                Thread.sleep(500);
                cb.executeSupplier(() -> mys.callServiceCB());
            } catch (Exception e) {
                System.out.println("\nEXCEPTION: " + e.getLocalizedMessage());
            } finally {
                // print some metrics
                System.out.println("Successful call count: " + cb.getMetrics().getNumberOfSuccessfulCalls()
                + " | Failed call count: " + cb.getMetrics().getNumberOfFailedCalls()
                + " | Failure rate %: " + cb.getMetrics().getFailureRate()
                + " | State: " + cb.getState());
            }
        }
    }
}
