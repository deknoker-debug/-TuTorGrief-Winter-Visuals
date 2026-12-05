package ru.tutorgrief.wintervisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import java.util.Random;

public class TuTorGriefClient implements ClientModInitializer {
    private static final Random RANDOM = new Random();
    private static int tick = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;
            tick++;

            if (client.world.getRegistryKey() == World.OVERWORLD && tick % 2 == 0) {
                Vec3d pos = client.player.getPos();
                for (int i = 0; i < 3; i++) {
                    client.world.addParticle(
                        ParticleTypes.SNOWFLAKE,
                        pos.x + RANDOM.nextDouble() * 24 - 12,
                        pos.y + 5 + RANDOM.nextDouble() * 12,
                        pos.z + RANDOM.nextDouble() * 24 - 12,
                        0, -0.05, 0
                    );
                }
            }
        });

        HudRenderCallback.EVENT.register((draw, tickCounter) -> renderHud(draw));
    }

    private static void renderHud(DrawContext draw) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        int width = client.getWindow().getScaledWidth();

        draw.fill(8, 8, 190, 43, 0xB8202938);
        draw.fill(8, 8, 11, 43, 0xFF65CFFF);

        draw.drawTextWithShadow(client.textRenderer, "TG TuTorGrief", 17, 13, 0xFF8DDCFF);
        draw.drawTextWithShadow(client.textRenderer, "FPS: " + client.getCurrentFps(), 17, 27, 0xFFFFFFFF);

        int ping = 0;
        if (client.getNetworkHandler() != null) {
            var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }
        draw.drawTextWithShadow(client.textRenderer, "Ping: " + ping, 105, 27, 0xFFFFFFFF);

        int x = width - 95;
        int y = 20;
        drawKey(draw, "W", x + 25, y, client.options.forwardKey.isPressed());
        drawKey(draw, "A", x, y + 25, client.options.leftKey.isPressed());
        drawKey(draw, "S", x + 25, y + 25, client.options.backKey.isPressed());
        drawKey(draw, "D", x + 50, y + 25, client.options.rightKey.isPressed());
        drawKey(draw, "SPACE", x + 5, y + 50, client.options.jumpKey.isPressed());

        if (client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target
                && target.isAlive()) {
            int bx = width / 2 - 90;
            int by = 65;
            draw.fill(bx, by, bx + 180, by + 48, 0xD8202938);
            draw.drawTextWithShadow(client.textRenderer, target.getName().getString(),
                    bx + 8, by + 7, 0xFF8DDCFF);
            draw.drawTextWithShadow(client.textRenderer,
                    String.format("HP: %.1f / %.1f", target.getHealth(), target.getMaxHealth()),
                    bx + 8, by + 23, 0xFFFFFFFF);
            draw.fill(bx + 8, by + 38, bx + 168, by + 43, 0xFF454545);
            int bar = (int)(160 * Math.max(0, target.getHealth() / target.getMaxHealth()));
            draw.fill(bx + 8, by + 38, bx + 8 + bar, by + 43, 0xFF55DD88);
        }

        int cx = width / 2;
        int cy = client.getWindow().getScaledHeight() / 2;
        draw.fill(cx - 1, cy - 5, cx + 1, cy + 5, 0xFF8DDCFF);
        draw.fill(cx - 5, cy - 1, cx + 5, cy + 1, 0xFF8DDCFF);
    }

    private static void drawKey(DrawContext draw, String name, int x, int y, boolean pressed) {
        int bg = pressed ? 0xFF397FA8 : 0xB8202938;
        draw.fill(x, y, x + 23, y + 22, bg);
        draw.drawBorder(x, y, 23, 22, 0xFF8DDCFF);
        int textWidth = MinecraftClient.getInstance().textRenderer.getWidth(name);
        draw.drawTextWithShadow(MinecraftClient.getInstance().textRenderer,
                name, x + (23 - textWidth) / 2, y + 7, 0xFFFFFFFF);
    }
  }
            
