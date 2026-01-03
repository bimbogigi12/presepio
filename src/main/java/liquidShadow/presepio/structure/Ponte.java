package liquidShadow.presepio.structure;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.pi4j.io.gpio.GpioController;
import com.pi4j.io.gpio.GpioFactory;
import com.pi4j.io.gpio.GpioPinDigitalOutput;
import com.pi4j.io.gpio.PinState;

import liquidShadow.presepio.ConfigPresepio;
import liquidShadow.presepio.IchangeHourListener;

public class Ponte implements IchangeHourListener {

	GpioPinDigitalOutput ledPonte = null;

	private static Logger LOG = LogManager.getLogger(Ponte.class);
	
	public Ponte() {
		final GpioController gpio = GpioFactory.getInstance();

		ledPonte = gpio.provisionDigitalOutputPin(ConfigPresepio.LED_PONTE, "PinLED", PinState.LOW);
	}

	public void changedHour(int newHour) {
		if ((newHour > 16 || newHour > 8) || ConfigPresepio.debug) {
			ledPonte.high();
		} else {
			ledPonte.low();
		}
	}

	@Override
	public void ended() {
		ledPonte.low();

	}

	@Override
	public void test() {
		LOG.info("Test Ponte");
		ledPonte.high();
		
	}

	@Override
	public void check() {
		LOG.info("Ponte {}", ledPonte.getState().getValue());
	}

}
