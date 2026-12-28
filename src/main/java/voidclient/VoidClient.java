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
    private static final java.util.ArrayDeque<Long> clicks = new java.util.ArrayDeque<>();
    private static boolean down;
    public static int color = 0, size = 1;
    private static int age;

    @Override public void onInitializeClient() {
        star();
        load();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding("Void Menu",
            InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
            KeyBinding.Category.create(Identifier.of("void", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.wasPressed()) mc.setScreen(new VoidScreen());
            cosmetics(mc);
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
            if (fps) ctx.drawTextWithShadow(mc.textRenderer, "Void | " + mc.getCurrentFps() + " FPS", 4, 4, COLORS[color]);
        });
        HudElementRegistry.addLast(Identifier.of("void", "extra"), (ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null) return;
            long now = System.currentTimeMillis();
            boolean attack = mc.options.attackKey.isPressed();
            if (attack && !down) clicks.add(now);
            down = attack;
            while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();
            if (coords) ctx.drawTextWithShadow(mc.textRenderer, String.format("XYZ %.0f %.0f %.0f",
                mc.player.getX(), mc.player.getY(), mc.player.getZ()), 4, 16, COLORS[color]);
            if (cps) ctx.drawTextWithShadow(mc.textRenderer, "CPS " + clicks.size(), 4, 28, COLORS[color]);
            if (keys) {
                var o = mc.options;
                key(ctx, "W", o.forwardKey.isPressed(), 26, 42);
                key(ctx, "A", o.leftKey.isPressed(), 4, 64);
                key(ctx, "S", o.backKey.isPressed(), 26, 64);
                key(ctx, "D", o.rightKey.isPressed(), 48, 64);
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
        for (boolean v : new boolean[]{crosshair, fps, halo, wings, horns, cloud, keys, coords, cps, car}) b.append(v ? '1' : '0');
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
            color = Integer.parseInt(l.get(1)); size = Integer.parseInt(l.get(2));
            for (int i = 0; i < 225; i++) pixels[i] = l.get(3).charAt(i) == '1';
        } catch (Exception ignored) { }
    }
}
