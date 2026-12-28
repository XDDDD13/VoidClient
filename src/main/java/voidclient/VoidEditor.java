package voidclient;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class VoidEditor extends Screen {
    private int held = -1;
    public VoidEditor() { super(Text.literal("Editor HUD")); }

    private boolean on(int i) {
        return new boolean[]{VoidClient.fps, VoidClient.coords, VoidClient.cps, VoidClient.keys,
            VoidClient.ping, VoidClient.effects, VoidClient.armor}[i];
    }

    private int find(double mx, double my) {
        for (int i = 0; i < 7; i++) {
            float x = Hud.baseX(i, width) + Hud.dx[i], y = Hud.baseY(i, height) + Hud.dy[i], s = Hud.scale[i];
            if (on(i) && mx >= x && my >= y && mx < x + Hud.SIZE[i][0] * s && my < y + Hud.SIZE[i][1] * s) return i;
        }
        return -1;
    }

    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        for (int i = 0; i < 7; i++) if (on(i)) {
            int x = (int) (Hud.baseX(i, width) + Hud.dx[i]), y = (int) (Hud.baseY(i, height) + Hud.dy[i]);
            ctx.fill(x, y, x + (int) (Hud.SIZE[i][0] * Hud.scale[i]), y + (int) (Hud.SIZE[i][1] * Hud.scale[i]),
                i == find(mx, my) ? 0x8035D6FF : 0x40FFFFFF);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "Arrastra: mover | Rueda: tamaño | Clic derecho: borrar | Esc: salir",
            width / 2, height - 60, 0xFFFFFFFF);
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        int i = find(click.x(), click.y());
        if (i < 0) return false;
        if (click.button() == 1) {
            if (i == 0) VoidClient.fps = false;
            else if (i == 1) VoidClient.coords = false;
            else if (i == 2) VoidClient.cps = false;
            else if (i == 3) VoidClient.keys = false;
            else if (i == 4) VoidClient.ping = false;
            else if (i == 5) VoidClient.effects = false;
            else VoidClient.armor = false;
            VoidClient.save();
        } else held = i;
        return true;
    }

    @Override public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (held < 0) return false;
        Hud.dx[held] += (float) offsetX;
        Hud.dy[held] += (float) offsetY;
        return true;
    }

    @Override public boolean mouseReleased(Click click) {
        held = -1;
        Hud.save();
        return true;
    }

    @Override public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        int i = find(mx, my);
        if (i < 0) return false;
        Hud.scale[i] = Math.max(0.5f, Math.min(3f, Hud.scale[i] + (float) vertical * 0.1f));
        Hud.save();
        return true;
    }

    @Override public boolean shouldPause() { return false; }
}
