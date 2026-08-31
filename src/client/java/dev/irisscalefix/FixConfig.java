package dev.irisscalefix;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Properties;

/**
 * Ported from the NeoForge-only "Window Resize Fix (Iris & Distant Horizons)" mod
 * (github.com/Zolo101/RenderScale/issues/59, author aimZG, MIT). Same knobs, same
 * defaults, same file format, just a Fabric entrypoint underneath.
 */
public final class FixConfig {
	private static final Path FILE = Paths.get("config", "irisscalefix.properties");
	private static volatile boolean depthIdentity = true;
	private static volatile boolean dhDepthSize = true;
	private static volatile boolean clearOldAttachment = true;
	private static volatile boolean dhReattach = true;
	private static volatile long lastModified = -1L;
	private static Thread watcher;

	private FixConfig() {
	}

	public static boolean depthIdentity() {
		return depthIdentity;
	}

	public static boolean dhDepthSize() {
		return dhDepthSize;
	}

	public static boolean clearOldAttachment() {
		return clearOldAttachment;
	}

	public static boolean dhReattach() {
		return dhReattach;
	}

	public static void load() {
		read();
		if (watcher == null) {
			watcher = new Thread(FixConfig::watch, "IrisScaleFix config watcher");
			watcher.setDaemon(true);
			watcher.start();
		}
	}

	private static void watch() {
		while (true) {
			try {
				Thread.sleep(500L);
			} catch (InterruptedException e) {
				return;
			}
			try {
				if (!Files.exists(FILE) || Files.getLastModifiedTime(FILE).toMillis() == lastModified) {
					continue;
				}
				read();
				IrisScaleFixClient.LOG.info(
					"[IrisScaleFix] config reloaded: depthIdentity={}, dhDepthSize={}, clearOldAttachment={}, dhReattach={}",
					depthIdentity, dhDepthSize, clearOldAttachment, dhReattach);
			} catch (IOException e) {
				// transient read during a concurrent write; picked up on the next poll
			}
		}
	}

	private static void read() {
		Properties properties = new Properties();
		try {
			if (Files.exists(FILE)) {
				try (InputStream in = Files.newInputStream(FILE)) {
					properties.load(in);
				}
				lastModified = Files.getLastModifiedTime(FILE).toMillis();
				if (!properties.stringPropertyNames().containsAll(
						List.of("depthIdentity", "dhDepthSize", "clearOldAttachment", "dhReattach"))) {
					write(properties);
				}
			} else {
				write(properties);
			}
		} catch (IOException e) {
			IrisScaleFixClient.LOG.warn("[IrisScaleFix] could not read {}: {}", FILE, e.toString());
			return;
		}
		depthIdentity = Boolean.parseBoolean(properties.getProperty("depthIdentity", "true"));
		dhDepthSize = Boolean.parseBoolean(properties.getProperty("dhDepthSize", "true"));
		clearOldAttachment = Boolean.parseBoolean(properties.getProperty("clearOldAttachment", "true"));
		dhReattach = Boolean.parseBoolean(properties.getProperty("dhReattach", "true"));
	}

	private static void write(Properties properties) throws IOException {
		Files.createDirectories(FILE.getParent());
		properties.putIfAbsent("depthIdentity", "true");
		properties.putIfAbsent("dhDepthSize", "true");
		properties.putIfAbsent("clearOldAttachment", "true");
		properties.putIfAbsent("dhReattach", "true");
		try (OutputStream out = Files.newOutputStream(FILE)) {
			properties.store(out, "Iris Scale Fix - each entry is one fix, and exists so it can be switched off to see what changes. Re-read while the game runs.");
		}
		lastModified = Files.getLastModifiedTime(FILE).toMillis();
	}
}
