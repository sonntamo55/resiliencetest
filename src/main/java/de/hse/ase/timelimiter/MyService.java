package de.hse.ase.timelimiter;

public class MyService {

    public String serviceCall(int blockForNSeconds) {
		try {
			Thread.sleep(blockForNSeconds * 1000);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		return "Hello World";
		
	}
}
