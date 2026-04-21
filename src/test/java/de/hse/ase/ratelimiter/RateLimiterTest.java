package de.hse.ase.ratelimiter;

import java.time.LocalTime;

import org.junit.Test;

public class RateLimiterTest {
    
    @Test
    public void test() throws InterruptedException {

		LowRateServiceCallerClient callerClient = new LowRateServiceCallerClient();

		// Make 20 calls using service client mimicking 20 parallel users.
		for (int i = 0; i < 20; i++) {
			System.out.println(LocalTime.now() + " Starting service call = " + (i + 1));
			new Thread(() -> callerClient.callService(), "service-call-" + (i + 1)).start();
			Thread.sleep(50);
		}

        // Wait until threads are processed
        Thread.sleep(20000);
	}

}
