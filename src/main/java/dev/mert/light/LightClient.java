package dev.mert.light;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.serialization.JsonOps;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.phys.AABB;
import org.lwjgl.glfw.GLFW;

public class LightClient implements ClientModInitializer {
	public static final int PURPLE = 0xA020F0;
	// Uyari siniri: 8 can = 4 kalp
	private static final float LOW_HEALTH = 8.0F;

	private static final Set<Entity> GLOWING = new HashSet<>();
	private static int soundCooldown = 0;

	public static boolean isGlowing(Entity entity) {
		return LightConfig.glow && entity.level().isClientSide() && GLOWING.contains(entity);
	}

	@Override
	public void onInitializeClient() {
		LightConfig.load();

		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("light", "main"));
		KeyMapping settings = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.light.settings", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (settings.consumeClick()) {
				client.setScreen(new LightScreen());
			}
			updateGlow(client);
			updateSound(client);
		});

		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("light", "low_health"), LightClient::renderWarning);
	}

	private static void updateGlow(Minecraft client) {
		GLOWING.clear();
		LocalPlayer self = client.player;
		if (self == null || client.level == null || !LightConfig.glow || self.isSpectator()) {
			return;
		}
		AttackRange range = self.entityAttackRange();
		double reach = maxReach(range, self.isCreative());
		double margin = range.hitboxMargin();

		for (Player other : client.level.players()) {
			if (other == self || !other.isAlive() || other.isSpectator() || other.isInvisibleTo(self)) {
				continue;
			}
			AABB box = other.getBoundingBox().inflate(margin);
			// Duvar arkasindaki oyuncular parlamaz.
			if (box.distanceToSqr(self.getEyePosition()) <= reach * reach && self.hasLineOfSight(other)) {
				GLOWING.add(other);
			}
		}
	}

	// Menzili oyunun kendi veri formatindan okur (kilic, mizrak, bos el).
	private static double maxReach(AttackRange range, boolean creative) {
		JsonElement json = AttackRange.CODEC.encodeStart(JsonOps.INSTANCE, range).result().orElse(null);
		if (json != null && json.isJsonObject()) {
			JsonObject o = json.getAsJsonObject();
			String[] keys = creative
					? new String[] {"max_creative_reach", "max_creative_range"}
					: new String[] {"max_reach", "max_range"};
			for (String key : keys) {
				if (o.has(key)) {
					return o.get(key).getAsDouble();
				}
			}
		}
		// Alan yazilmamissa varsayilan degerdedir.
		return creative ? 5.0 : 3.0;
	}

	private static boolean isLow(LocalPlayer p) {
		return p != null && p.isAlive() && !p.isCreative() && !p.isSpectator() && p.getHealth() <= LOW_HEALTH;
	}

	private static void updateSound(Minecraft client) {
		LocalPlayer p = client.player;
		if (!LightConfig.warning || !LightConfig.sound || !isLow(p) || client.isPaused()) {
			soundCooldown = 0;
			return;
		}
		if (soundCooldown-- > 0) {
			return;
		}
		// Can azaldikca: daha sik, daha yuksek, daha ince ses.
		float danger = 1.0F - p.getHealth() / LOW_HEALTH;
		soundCooldown = Math.round(30 - 25 * danger);
		client.getSoundManager().play(SimpleSoundInstance.forUI(
				SoundEvents.NOTE_BLOCK_PLING.value(), 1.0F + danger, 0.5F + 0.5F * danger));
	}

	private static void renderWarning(GuiGraphics g, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer p = client.player;
		if (!LightConfig.warning || !isLow(p)) {
			return;
		}
		float danger = 1.0F - p.getHealth() / LOW_HEALTH;
		double speed = 250.0 - 170.0 * danger;
		int size = 32 + (int) (4 * Math.abs(Math.sin(System.currentTimeMillis() / speed)));
		int x = g.guiWidth() / 2;
		int y = g.guiHeight() / 4;

		g.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace("hud/heart/full"),
				x - size / 2, y - size / 2, size, size);

		float hearts = (float) Math.ceil(p.getHealth()) / 2.0F;
		String text = (hearts == (int) hearts ? String.valueOf((int) hearts) : String.format(Locale.ROOT, "%.1f", hearts)) + " kalp";
		g.drawCenteredString(client.font, text, x, y + 22, 0xFFFF5555);
	}
}
