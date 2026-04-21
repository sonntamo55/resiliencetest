package de.hse.ase.circuitbreaker;

import de.hse.ase.BadProcessingException;

/**
 * A service implementation
 */
public class MyService {
    
    private int counterCB = 0;

    public String callServiceCB() {
        counterCB++;
        System.out.println("Counter: " + counterCB + " - " + System.currentTimeMillis());

        if (counterCB <= 20 || counterCB >= 45) {
            return "SUCCESS";
        } else {
            throw new BadProcessingException("Something bad happened");
        }
    }
}