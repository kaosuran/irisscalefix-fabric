package dev.irisscalefix;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class IrisScaleFixClient implements ClientModInitializer {
	public static final String ID = "irisscalefix";
	public static final Logger LOG = LoggerFactory.getLogger("IrisScaleFix");

	@Override
	public void onInitializeClient() {
		FixConfig.load();
		LOG.info("[IrisScaleFix] watching the depth texture Iris and Distant Horizons use");
	}
}
