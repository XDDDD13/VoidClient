package voidclient;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

public class VoidTitle extends Screen {
    private static final String[] LABELS = {"Singleplayer", "Multiplayer", "Void menu", "Options", "Quit Game"};
    public VoidTitle() { super(Text.literal("Void Client")); }

    // x, y, ancho, alto de cada botón
    private int[] rect(int i) {
        int x = width / 2 - 100, y = height / 2 - 30;
        if (i < 3) return new int[]{x, y + i * 24, 200, 20};
        return new int[]{x + (i - 3) * 102, y + 80, 98, 20};
    }

    private boolean inside(int[] r, double x, double y) {
        return x >= r[0] && y >= r[1] && x < r[0] + r[2] && y < r[1] + r[3];
    }

    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xFF23272F, 0xFF0C0E12);
        long t = System.currentTimeMillis();
        for (int w = 0; w < 3; w++) for (int x = 0; x < width; x += 2) {
            int y = (int) (height * (.35 + w * .2) + Math.sin(x * .012 + w * 2 + t / 2500.0) * height * .1);
            ctx.fillGradient(x, y, x + 2, y + 45, 0x309FB4D0, 0x00000000);
            ctx.fill(x, y, x + 2, y + 1, 0x50C8D6EA);
        }
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(width / 2f, height / 2f - 80);
        ctx.getMatrices().scale(3f, 3f);
        ctx.drawCenteredTextWithShadow(textRenderer, "V  Void Client", 0, 0, 0xFFFFFFFF);
        ctx.getMatrices().popMatrix();
        for (int i = 0; i < LABELS.length; i++) {
            int[] r = rect(i);
            boolean hover = inside(r, mx, my);
            ctx.fill(r[0], r[1], r[0] + r[2], r[1] + r[3], hover ? 0xFF8FA3C4 : 0xFF3A4150);
            ctx.fill(r[0] + 1, r[1] + 1, r[0] + r[2] - 1, r[1] + r[3] - 1, hover ? 0xFF2A3344 : 0xE0171A22);
            ctx.drawCenteredTextWithShadow(textRenderer, LABELS[i], r[0] + r[2] / 2, r[1] + 6, 0xFFFFFFFF);
        }
        String name = client.getSession().getUsername();
        int nw = textRenderer.getWidth(name) + 20;
        ctx.fill(width - nw - 8, 8, width - 8, 28, 0xE0171A22);
        ctx.drawTextWithShadow(textRenderer, name, width - nw + 2, 14, 0xFFFFFFFF);
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        for (int i = 0; i < LABELS.length; i++) if (inside(rect(i), click.x(), click.y())) {
            if (i == 0) client.setScreen(new SelectWorldScreen(this));
            else if (i == 1) client.setScreen(new MultiplayerScreen(this));
            else if (i == 2) client.setScreen(new VoidScreen());
            else if (i == 3) client.setScreen(new OptionsScreen(this, client.options));
            else client.scheduleStop();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public boolean shouldCloseOnEsc() { return false; }
}
