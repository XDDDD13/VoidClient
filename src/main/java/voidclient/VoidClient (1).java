package voidclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import javax.imageio.ImageIO;
import java.nio.file.*;

public class VoidClient implements ClientModInitializer {
    public static final int[] COLORS = {0xFF35D6FF, 0xFFFFFFFF, 0xFFB45CFF, 0xFFFF5C9A, 0xFF5CFF8A};
    public static boolean[] pixels = new boolean[225];
    public static boolean crosshair = true, fps = true, halo, wings, horns, cloud;
    public static boolean keys = true, coords = true, cps = true, car;
    public static boolean armor = true, ping = true, effects = true, sprint;
    private static final java.util.ArrayDeque<Long> clicks = new java.util.ArrayDeque<>();
    private static boolean down;
    public static int color = 0, size = 1;
    private static int age;

    @Override public void onInitializeClient() {
        star();
        load();
        Hud.load();
        Music.start();
        HudElementRegistry.addLast(Identifier.of("void", "music"), (ctx, tick) -> Music.draw(ctx));
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding("Void Menu",
            InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
            KeyBinding.Category.create(Identifier.of("void", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.wasPressed()) mc.setScreen(new VoidScreen());
            cosmetics(mc);
            if (sprint && mc.player != null && mc.currentScreen == null) mc.options.sprintKey.setPressed(true);
            if (mc.currentScreen != null && mc.currentScreen.getClass() == net.minecraft.client.gui.screen.TitleScreen.class)
                mc.setScreen(new VoidTitle());
        });
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (ctx, tick) -> {
            if (!crosshair) { original.render(ctx, tick); return; }
            if (!MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) return;
            int x0 = (ctx.getScaledWindowWidth() - 15 * size) / 2, y0 = (ctx.getScaledWindowHeight() - 15 * size) / 2;
            for (int i = 0; i < 225; i++) if (pixels[i]) {
                int x = x0 + i % 15 * size, y = y0 + i / 15 * size;
                ctx.fill(x, y, x + size, y + size, 0xFFFFFFFF);
            }
        });
        HudElementRegistry.addLast(Identifier.of("void", "fps"), (ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (fps) Hud.at(ctx, 0, () -> ctx.drawTextWithShadow(mc.textRenderer, "Void | " + mc.getCurrentFps() + " FPS", 4, 4, COLORS[color]));
        });
        HudElementRegistry.addLast(Identifier.of("void", "pvp"), (ctx, tick) -> pvpHud(ctx, MinecraftClient.getInstance()));
        HudElementRegistry.addLast(Identifier.of("void", "extra"), (ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null) return;
            long now = System.currentTimeMillis();
            boolean attack = mc.options.attackKey.isPressed();
            if (attack && !down) clicks.add(now);
            down = attack;
            while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();
            if (coords) Hud.at(ctx, 1, () -> ctx.drawTextWithShadow(mc.textRenderer, String.format("XYZ %.0f %.0f %.0f",
                mc.player.getX(), mc.player.getY(), mc.player.getZ()), 4, 16, COLORS[color]));
            if (cps) Hud.at(ctx, 2, () -> ctx.drawTextWithShadow(mc.textRenderer, "CPS " + clicks.size(), 4, 28, COLORS[color]));
            if (keys) Hud.at(ctx, 3, () -> {
                var o = mc.options;
                key(ctx, "W", o.forwardKey.isPressed(), 26, 42);
                key(ctx, "A", o.leftKey.isPressed(), 4, 64);
                key(ctx, "S", o.backKey.isPressed(), 26, 64);
                key(ctx, "D", o.rightKey.isPressed(), 48, 64);
            });
        });
    }

    private static void pvpHud(net.minecraft.client.gui.DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        if (armor) Hud.at(ctx, 6, () -> {
            var slots = new net.minecraft.entity.EquipmentSlot[]{net.minecraft.entity.EquipmentSlot.HEAD,
                net.minecraft.entity.EquipmentSlot.CHEST, net.minecraft.entity.EquipmentSlot.LEGS,
                net.minecraft.entity.EquipmentSlot.FEET, net.minecraft.entity.EquipmentSlot.MAINHAND};
            for (int i = 0; i < slots.length; i++) {
                var stack = mc.player.getEquippedStack(slots[i]);
                if (stack.isEmpty()) continue;
                ctx.drawItem(stack, w - 22, h / 2 - 45 + i * 18);
                ctx.drawStackOverlay(mc.textRenderer, stack, w - 22, h / 2 - 45 + i * 18);
            }
        });
        if (ping && mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) Hud.at(ctx, 4, () -> ctx.drawTextWithShadow(mc.textRenderer, "Ping " + entry.getLatency() + " ms", 4, 90, COLORS[color]));
        }
        if (effects) Hud.at(ctx, 5, () -> {
            int y = 102;
            for (var e : mc.player.getStatusEffects()) {
                String t = e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1)
                    + (e.isInfinite() ? "" : " (" + e.getDuration() / 20 + "s)");
                ctx.drawTextWithShadow(mc.textRenderer, t, 4, y, 0xFFFFFFFF);
                y += 11;
            }
        });
    }

    private static void key(net.minecraft.client.gui.DrawContext ctx, String t, boolean on, int x, int y) {
        ctx.fill(x, y, x + 20, y + 20, on ? COLORS[color] : 0x90000000);
        ctx.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, t, x + 7, y + 6, on ? 0xFF000000 : 0xFFFFFFFF);
    }

    public static void star() {
        try (var in = VoidClient.class.getResourceAsStream("/assets/void/estrella_blanca.png")) {
            var img = ImageIO.read(in);
            for (int i = 0; i < 225; i++) pixels[i] = (img.getRGB(i % 15, i / 15) >>> 24) > 127;
        } catch (Exception e) { e.printStackTrace(); }
    }

    // Cosméticos de partículas: solo los ves tú, en tercera persona (F5)
    private static void cosmetics(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.isPaused() || ++age % 3 != 0) return;
        if (mc.options.getPerspective().isFirstPerson()) return;
        double yaw = Math.toRadians(mc.player.bodyYaw);
        if (halo) for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            dot(mc, yaw, Math.cos(a) * .35, 2.3, Math.sin(a) * .35);
        }
        for (int s = -1; s <= 1; s += 2) for (int i = 1; i <= 5; i++) {
            if (wings) {
                dot(mc, yaw, s * i * .2, 1.2 + i * .12, -.35);
                dot(mc, yaw, s * i * .2, 1.0 + i * .03, -.35);
            }
            if (horns) dot(mc, yaw, s * (.2 + i * .05), 1.9 + i * .1, 0);
        }
        if (car) {
            for (int i = -4; i <= 4; i++) for (int s = -1; s <= 1; s += 2) {
                dot(mc, yaw, s * .7, .25, i * .3);
                dot(mc, yaw, s * .7, .65, i * .3);
                if (Math.abs(i) <= 2) { dot(mc, yaw, i * .35, .45, 1.2); dot(mc, yaw, i * .35, .45, -1.2); }
            }
        }
        if (cloud) for (int i = 0; i < 4; i++)
            mc.world.addParticleClient(ParticleTypes.CLOUD, mc.player.getX() + Math.random() - .5,
                mc.player.getY(), mc.player.getZ() + Math.random() - .5, 0, 0, 0);
    }

    private static void dot(MinecraftClient mc, double yaw, double side, double up, double front) {
        double x = mc.player.getX() + side * Math.cos(yaw) - front * Math.sin(yaw);
        double z = mc.player.getZ() + side * Math.sin(yaw) + front * Math.cos(yaw);
        mc.world.addParticleClient(ParticleTypes.ELECTRIC_SPARK, x, mc.player.getY() + up, z, 0, 0, 0);
    }

    private static Path file() { return MinecraftClient.getInstance().runDirectory.toPath().resolve("void.txt"); }

    public static void save() {
        StringBuilder b = new StringBuilder();
        for (boolean v : new boolean[]{crosshair, fps, halo, wings, horns, cloud, keys, coords, cps, car, armor, ping, effects, sprint, Music.on}) b.append(v ? '1' : '0');
        b.append('\n').append(color).append('\n').append(size).append('\n');
        for (boolean v : pixels) b.append(v ? '1' : '0');
        try { Files.writeString(file(), b); } catch (Exception e) { e.printStackTrace(); }
    }

    private static void load() {
        try {
            var l = Files.readAllLines(file());
            String f = l.get(0);
            crosshair = f.charAt(0) == '1'; fps = f.charAt(1) == '1'; halo = f.charAt(2) == '1';
            wings = f.charAt(3) == '1'; horns = f.charAt(4) == '1'; cloud = f.charAt(5) == '1';
            if (f.length() > 8) { keys = f.charAt(6) == '1'; coords = f.charAt(7) == '1'; cps = f.charAt(8) == '1'; }
            if (f.length() > 9) car = f.charAt(9) == '1';
            if (f.length() > 13) { armor = f.charAt(10) == '1'; ping = f.charAt(11) == '1'; effects = f.charAt(12) == '1'; sprint = f.charAt(13) == '1'; }
            if (f.length() > 14) Music.on = f.charAt(14) == '1';
            color = Integer.parseInt(l.get(1)); size = Integer.parseInt(l.get(2));
            for (int i = 0; i < 225; i++) pixels[i] = l.get(3).charAt(i) == '1';
        } catch (Exception ignored) { }
    }
}
