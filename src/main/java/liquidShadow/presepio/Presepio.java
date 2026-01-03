package liquidShadow.presepio;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.pi4j.io.gpio.GpioController;
import com.pi4j.io.gpio.GpioFactory;
import com.pi4j.io.gpio.GpioPinDigitalInput;
import com.pi4j.io.gpio.PinPullResistance;
import com.pi4j.io.gpio.PinState;

import liquidShadow.presepio.structure.Capanna;
import liquidShadow.presepio.structure.CasePopolo;
import liquidShadow.presepio.structure.Fuoco;
import liquidShadow.presepio.structure.Ponte;
import liquidShadow.presepio.structure.Pozzo;
import liquidShadow.presepio.structure.Stelle;

public class Presepio {

	private static int hour = ConfigPresepio.BEGINHOUR;
	private static boolean running = false;
	private static boolean isTestMode = false;
	
	private static int daysGone = 0;
	
	private static List<IchangeHourListener> structures = new ArrayList<>();
	
	private static Logger LOG = LogManager.getLogger(Presepio.class);
	
	public static void main(String[] args) {

		
		
		final GpioController gpio = GpioFactory.getInstance();
		final GpioPinDigitalInput startButton = gpio.provisionDigitalInputPin(ConfigPresepio.buttonStartPosition, PinPullResistance.PULL_DOWN);
		gpio.provisionDigitalOutputPin(ConfigPresepio.PIN_TEST, "PinLED", PinState.HIGH);
		
		structures.add(new Capanna());
		structures.add(new Pozzo());
		structures.add(new Fuoco());
		//structures.add(new Pizzaiolo());
		structures.add(new CasePopolo());
		//structures.add(new Sole());
		structures.add(new Stelle());
		structures.add(new Ponte());
		//structures.add(new Fiume());
		
		isTestMode = args.length > 0 && "1".equals(args[0]);
		
		if (isTestMode) {
			test();
		}
		
		beginTime();
		
		while(true) {
			
			itsCrhistmasTime();
			
			if (startButton.getState().isHigh() && !running) {
				beginTime();		
			}
			
			if (running) {
				nextHour();
				if (daysGone >= ConfigPresepio.stopAfterDays) {
					stopTime();
					if (isTestMode) {
						checkStructure();
					}
				}
			}
			
			try {
				Thread.sleep(25);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
	}
	
	private static void itsCrhistmasTime() {
		Calendar cal = new GregorianCalendar();
		boolean isChristmasDay = cal.get(Calendar.DAY_OF_MONTH) == 25;
		
		int hour = cal.get(Calendar.HOUR);
		int minute = cal.get(Calendar.MINUTE);
		
		if (hour > 12 && hour < 20 && !running) {
			if (minute % 10 == 0 && isChristmasDay) {
				beginTime();
			} else {
				if(minute == 00 || minute == 30) {
					beginTime();	
				}	
			}
			
			
		}
	}
	
	private static void test() {
		LOG.info("Start TEST");
		for (IchangeHourListener struct: structures) {
			struct.test();
			try {
				Thread.sleep(3000);
			}catch (InterruptedException e) {
				e.printStackTrace();
			}
			struct.ended();
		}
		
		LOG.info("End TEST");
	}

	private static void beginTime() {
		//test();
		running = true;
		LOG.info("Start Presepe");
	}
	
	private static void stopTime() {
		hour = ConfigPresepio.BEGINHOUR;
		daysGone = 0;
		running = false;
		LOG.info("Stop Presepe");
		
		for (IchangeHourListener struct: structures) {
			struct.ended();
		}
		writeStatusFile();
	}
	
	private static void checkStructure() {
		LOG.info("check Strucures");
		
		for (IchangeHourListener struct: structures) {
			struct.check();
		}
	}
	
	private static void nextHour() {
		hour++;
		
		if (hour % 24 ==0) {
			hour = 0;
			daysGone++;
		}
		
		LOG.info("Hour "+hour+" day "+daysGone);
		
		for (IchangeHourListener struct: structures) {
			struct.changedHour(hour);
		}
		
		writeStatusFile();
		
		try {
			Thread.sleep(ConfigPresepio.WAIT_TIME_FOR_HOUR);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}

	private static void writeStatusFile() {
		try {
			PrintWriter writer = new PrintWriter("/home/pi/project/presepe/runPresepeStatus.txt", "UTF-8");
			writer.println("hour="+hour);
			writer.println("sound=1");
			writer.println("running="+(running?"1":"0"));		
			writer.close();
		} catch(Exception ex) {
			
			LOG.error(ex);
		}
	}
	
}
