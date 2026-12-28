package voidclient;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class VoidScreen extends Screen {
    private static final int W = 400, H = 230;
    private static int tab = 0;
    private record Hit(int x, int y, int w, int h, Runnable action) {}
    private final List<Hit> hits = new ArrayList<>();
    private DrawContext ctx;
    private int mx, my;

    public VoidScreen() { super(Text.literal("Void")); }
    private final long opened = System.currentTimeMillis();
    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }
    private int accent() { return VoidClient.COLORS[VoidClient.color]; }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        ctx = context; mx = mouseX - left(); my = mouseY - top();
        hits.clear();
        float p = Math.min(1f, (System.currentTimeMillis() - opened) / 250f);
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(0, (1 - p) * (1 - p) * 60);
        box(0, 0, W, H, 0xE60D2F5E);
        box(0, 0, 110, H, 0xF0081F45);
        box(0, 0, W, 2, accent());
        text("VOID CLIENT", 14, 14, accent());
        String[] tabs = {"Miras", "Cosméticos", "HUD", "Ajustes"};
        for (int i = 0; i < tabs.length; i++) {
            int n = i, y = 38 + i * 26;
            card(8, y, 94, 22, tab == i, () -> tab = n);
            text(tabs[i], 18, y + 7, tab == i ? 0xFF06152E : 0xFFFFFFFF);
        }
        text("Esc para cerrar", 12, H - 16, 0xFF7F9BC4);
        text(tabs[tab], 126, 14, 0xFFFFFFFF);
        box(126, 28, W - 142, 1, 0x60FFFFFF);
        if (tab == 0) crosshairs();
        else if (tab == 1) {
            toggle("Halo", 0, VoidClient.halo, () -> VoidClient.halo ^= true);
            toggle("Alas", 1, VoidClient.wings, () -> VoidClient.wings ^= true);
            toggle("Cuernos", 2, VoidClient.horns, () -> VoidClient.horns ^= true);
            toggle("Nube", 3, VoidClient.cloud, () -> VoidClient.cloud ^= true);
            toggle("Carro", 4, VoidClient.car, () -> VoidClient.car ^= true);
        } else if (tab == 2) {
            toggle("FPS", 0, VoidClient.fps, () -> VoidClient.fps ^= true);
            toggle("CPS", 1, VoidClient.cps, () -> VoidClient.cps ^= true);
            toggle("Keystrokes", 2, VoidClient.keys, () -> VoidClient.keys ^= true);
            toggle("Spotify", 8, Music.on, () -> Music.on ^= true);
            card(258, 190, 126, 24, false, () -> client.setScreen(new VoidEditor()));
            text("Editar HUD", 266, 198, 0xFFFFFFFF);
            toggle("Coordenadas", 3, VoidClient.coords, () -> VoidClient.coords ^= true);
            toggle("Armadura", 4, VoidClient.armor, () -> VoidClient.armor ^= true);
            toggle("Ping", 5, VoidClient.ping, () -> VoidClient.ping ^= true);
            toggle("Efectos", 6, VoidClient.effects, () -> VoidClient.effects ^= true);
            toggle("Auto sprint", 7, VoidClient.sprint, () -> {
                VoidClient.sprint ^= true;
                if (!VoidClient.sprint) client.options.sprintKey.setPressed(false);
            });
        } else {
            text("Color del tema", 126, 40, 0xFFFFFFFF);
            for (int i = 0; i < VoidClient.COLORS.length; i++) {
                int n = i, x = 126 + i * 30;
                if (VoidClient.color == i) box(x - 2, 54, 26, 26, 0xFFFFFFFF);
                box(x, 56, 22, 22, VoidClient.COLORS[i]);
                hits.add(new Hit(x, 56, 22, 22, () -> VoidClient.color = n));
            }
        }
        ctx.getMatrices().popMatrix();
    }

    private void crosshairs() {
        for (int i = 0; i < 225; i++)
            box(126 + i % 15 * 10, 40 + i / 15 * 10, 9, 9, VoidClient.pixels[i] ? 0xFFFFFFFF : 0xFF16264A);
        action("Estrella", 0, VoidClient::star);
        action("Cruz", 1, () -> { for (int i = 0; i < 225; i++)
            VoidClient.pixels[i] = (i % 15 == 7 && Math.abs(i / 15 - 7) < 5) || (i / 15 == 7 && Math.abs(i % 15 - 7) < 5); });
        action("Punto", 2, () -> { Arrays.fill(VoidClient.pixels, false); VoidClient.pixels[112] = true; });
        action("Borrar", 3, () -> Arrays.fill(VoidClient.pixels, false));
        action("Tamaño: " + VoidClient.size, 4, () -> VoidClient.size = VoidClient.size % 3 + 1);
        action(VoidClient.crosshair ? "Activada" : "Desactivada", 5, () -> VoidClient.crosshair ^= true);
    }

    private void box(int x, int y, int w, int h, int c) { ctx.fill(left() + x, top() + y, left() + x + w, top() + y + h, c); }
    private void text(String s, int x, int y, int c) { ctx.drawTextWithShadow(textRenderer, s, left() + x, top() + y, c); }

    private void card(int x, int y, int w, int h, boolean selected, Runnable action) {
        boolean hover = mx >= x && my >= y && mx < x + w && my < y + h;
        box(x, y, w, h, selected ? accent() : hover ? 0xFF2D63AE : 0xFF17457F);
        hits.add(new Hit(x, y, w, h, action));
    }

    private void action(String label, int row, Runnable action) {
        int y = 40 + row * 25;
        card(290, y, 96, 21, false, action);
        text(label, 298, y + 7, 0xFFFFFFFF);
    }

    private void toggle(String label, int i, boolean on, Runnable action) {
        int x = 126 + i % 2 * 132, y = 40 + i / 2 * 36;
        card(x, y, 126, 30, false, action);
        text(label, x + 8, y + 11, 0xFFFFFFFF);
        box(x + 96, y + 10, 22, 10, on ? accent() : 0xFF0A1C3A);
        box(x + (on ? 109 : 97), y + 11, 8, 8, 0xFFFFFFFF);
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        double x = click.x() - left(), y = click.y() - top();
        if (tab == 0 && x >= 126 && y >= 40 && x < 276 && y < 190) {
            VoidClient.pixels[(int) (y - 40) / 10 * 15 + (int) (x - 126) / 10] ^= true;
            VoidClient.save();
            return true;
        }
        for (Hit h : hits) if (x >= h.x && y >= h.y && x < h.x + h.w && y < h.y + h.h) {
            h.action.run();
            VoidClient.save();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public boolean shouldPause() { return false; }
}
