package de.hse.ase.cache;

import java.text.SimpleDateFormat;
import java.util.Date;

public class MyService {

	public String serviceCall() {
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
		Date date = new Date();
		System.out.println("Service called: " + format.format(date.getTime()));
		return "HSE";
	}
}
