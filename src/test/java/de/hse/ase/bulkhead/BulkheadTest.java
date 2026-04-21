package de.hse.ase.bulkhead;

import java.time.LocalTime;

import org.junit.Test;

public class BulkheadTest {

    @Test
    public void test() throws InterruptedException {
        ServiceCallerClient callerClient = new ServiceCallerClient();

        // Make 20 calls using service client mimicking 20 parallel users.
        for (int i = 0; i < 20; i++) {
            System.out.println(LocalTime.now() + " Starting service call = " + (i + 1));
            new Thread(() -> callerClient.callService(), "service-call-" + (i + 1)).start();
            Thread.sleep(50);
        }
        // Wait until all threads are finished
        Thread.sleep(10000);
    }
}
