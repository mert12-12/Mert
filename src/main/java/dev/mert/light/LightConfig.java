package dev.mert.light;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class LightConfig {
	public static boolean glow = true;
	public static boolean warning = true;
	public static boolean sound = true;
	public static boolean noShake = true;

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("light.properties");

	public static void load() {
		if (!Files.exists(FILE)) {
			return;
		}
		Properties p = new Properties();
		try (Reader r = Files.newBufferedReader(FILE)) {
			p.load(r);
		} catch (IOException e) {
			return;
		}
		glow = Boolean.parseBoolean(p.getProperty("glow", "true"));
		warning = Boolean.parseBoolean(p.getProperty("warning", "true"));
		sound = Boolean.parseBoolean(p.getProperty("sound", "true"));
		noShake = Boolean.parseBoolean(p.getProperty("noShake", "true"));
	}

	public static void save() {
		Properties p = new Properties();
		p.setProperty("glow", String.valueOf(glow));
		p.setProperty("warning", String.valueOf(warning));
		p.setProperty("sound", String.valueOf(sound));
		p.setProperty("noShake", String.valueOf(noShake));
		try (Writer w = Files.newBufferedWriter(FILE)) {
			p.store(w, "light");
		} catch (IOException e) {
			// Ayar kaydedilemezse oyun devam etsin.
		}
	}
}
