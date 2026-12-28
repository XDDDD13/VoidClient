package voidclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.nio.file.*;

public class Hud {
    // FPS, coords, CPS, keys, ping, efectos, armadura
    public static final int[][] SIZE = {{90, 10}, {110, 10}, {40, 10}, {64, 42}, {70, 10}, {110, 44}, {18, 90}};
    public static final float[] dx = new float[7], dy = new float[7], scale = {1, 1, 1, 1, 1, 1, 1};

    public static int baseX(int i, int w) { return i == 6 ? w - 22 : 4; }
    public static int baseY(int i, int h) { return i == 6 ? h / 2 - 45 : new int[]{4, 16, 28, 42, 90, 102}[i]; }

    public static void at(DrawContext ctx, int i, Runnable draw) {
        int x = baseX(i, ctx.getScaledWindowWidth()), y = baseY(i, ctx.getScaledWindowHeight());
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x + dx[i], y + dy[i]);
        ctx.getMatrices().scale(scale[i], scale[i]);
        ctx.getMatrices().translate(-x, -y);
        draw.run();
        ctx.getMatrices().popMatrix();
    }

    private static Path file() { return MinecraftClient.getInstance().runDirectory.toPath().resolve("void_hud.txt"); }

    public static void save() {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < 7; i++) b.append(dx[i]).append(' ').append(dy[i]).append(' ').append(scale[i]).append('\n');
        try { Files.writeString(file(), b); } catch (Exception e) { e.printStackTrace(); }
    }

    public static void load() {
        try {
            var lines = Files.readAllLines(file());
            for (int i = 0; i < 7; i++) {
                String[] p = lines.get(i).split(" ");
                dx[i] = Float.parseFloat(p[0]); dy[i] = Float.parseFloat(p[1]); scale[i] = Float.parseFloat(p[2]);
            }
        } catch (Exception ignored) { }
    }
}
