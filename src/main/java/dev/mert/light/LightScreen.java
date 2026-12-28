package dev.mert.light;

import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class LightScreen extends Screen {
	public LightScreen() {
		super(Component.literal("light ayarları"));
	}

	@Override
	protected void init() {
		int y = height / 2 - 60;
		toggle(y, "Mor parlama", () -> LightConfig.glow, () -> LightConfig.glow = !LightConfig.glow);
		toggle(y + 24, "Can uyarısı", () -> LightConfig.warning, () -> LightConfig.warning = !LightConfig.warning);
		toggle(y + 48, "Uyarı sesi", () -> LightConfig.sound, () -> LightConfig.sound = !LightConfig.sound);
		toggle(y + 72, "Sarsıntı engelleme", () -> LightConfig.noShake, () -> LightConfig.noShake = !LightConfig.noShake);
		addRenderableWidget(Button.builder(Component.literal("Tamam"), b -> onClose())
				.bounds(width / 2 - 100, y + 108, 200, 20).build());
	}

	private void toggle(int y, String name, BooleanSupplier value, Runnable flip) {
		addRenderableWidget(Button.builder(label(name, value.getAsBoolean()), b -> {
			flip.run();
			LightConfig.save();
			b.setMessage(label(name, value.getAsBoolean()));
		}).bounds(width / 2 - 100, y, 200, 20).build());
	}

	private static Component label(String name, boolean on) {
		return Component.literal(name + ": " + (on ? "AÇIK" : "KAPALI"));
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.render(g, mouseX, mouseY, delta);
		g.drawCenteredString(font, title, width / 2, height / 2 - 82, 0xFFC77DFF);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
