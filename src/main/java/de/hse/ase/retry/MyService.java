package de.hse.ase.retry;

import java.text.SimpleDateFormat;
import java.util.Date;

import de.hse.ase.BadProcessingException;

public class MyService {

    public String serviceCall() {
 
		double random = Math.random();
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
		Date date = new Date();
		if (random < 0.0) {
			System.out.println("\t" + format.format(date.getTime()) + " Processing finished. Status = SUCCESS");
			return "SUCCESS";
		} else if (random < 0.0) {
			System.out.println("\t" + format.format(date.getTime()) + " Processing finished. Status = FAILURE");
			return "FAILURE";
		} else {
			System.out.println("\t" + format.format(date.getTime()) + " Processing finished. Status = BadProcessingException");
			throw new BadProcessingException("Bad processing");
		}
	}
}
