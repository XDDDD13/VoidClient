package voidclient;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.util.Arrays;

public class VoidScreen extends Screen {
    private static int tab = 0;
    public VoidScreen() { super(Text.literal("Void")); }
    private int left() { return width / 2 - 150; }
    private int top() { return height / 2 - 100; }

    @Override protected void init() {
        String[] tabs = {"Miras", "Cosméticos", "HUD y color"};
        for (int i = 0; i < tabs.length; i++) { int n = i; button(tabs[i], 8, 30 + i * 24, 80, () -> tab = n); }
        if (tab == 0) {
            button("Estrella", 200, 30, 90, VoidClient::star);
            button("Cruz", 200, 54, 90, () -> { for (int i = 0; i < 225; i++)
                VoidClient.pixels[i] = (i % 15 == 7 && Math.abs(i / 15 - 7) < 5) || (i / 15 == 7 && Math.abs(i % 15 - 7) < 5); });
            button("Punto", 200, 78, 90, () -> { Arrays.fill(VoidClient.pixels, false); VoidClient.pixels[112] = true; });
            button("Borrar", 200, 102, 90, () -> Arrays.fill(VoidClient.pixels, false));
            button("Tamaño: " + VoidClient.size, 200, 126, 90, () -> VoidClient.size = VoidClient.size % 3 + 1);
            button(on("Activa", VoidClient.crosshair), 200, 150, 90, () -> VoidClient.crosshair ^= true);
        } else if (tab == 1) {
            button(on("Halo", VoidClient.halo), 110, 30, 150, () -> VoidClient.halo ^= true);
            button(on("Alas", VoidClient.wings), 110, 54, 150, () -> VoidClient.wings ^= true);
            button(on("Cuernos", VoidClient.horns), 110, 78, 150, () -> VoidClient.horns ^= true);
            button(on("Nube", VoidClient.cloud), 110, 102, 150, () -> VoidClient.cloud ^= true);
            button(on("Carro", VoidClient.car), 110, 126, 150, () -> VoidClient.car ^= true);
        } else {
            button(on("FPS", VoidClient.fps), 110, 30, 150, () -> VoidClient.fps ^= true);
            button(on("Keystrokes", VoidClient.keys), 110, 78, 150, () -> VoidClient.keys ^= true);
            button(on("Coordenadas", VoidClient.coords), 110, 102, 150, () -> VoidClient.coords ^= true);
            button(on("CPS", VoidClient.cps), 110, 126, 150, () -> VoidClient.cps ^= true);
            button("Cambiar color", 110, 150, 150, () -> VoidClient.color = (VoidClient.color + 1) % VoidClient.COLORS.length);
        }
    }

    private String on(String s, boolean v) { return s + (v ? ": SÍ" : ": NO"); }

    private void button(String label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
            action.run(); VoidClient.save(); clearAndInit();
        }).dimensions(left() + x, top() + y, w, 20).build());
    }

    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(left(), top(), left() + 300, top() + 200, 0xC81565C0);
        ctx.fill(left() + 4, top() + 26, left() + 92, top() + 196, 0xB00A3A78);
        ctx.fill(left(), top(), left() + 300, top() + 3, VoidClient.COLORS[VoidClient.color]);
        ctx.drawTextWithShadow(textRenderer, "VOID CLIENT", left() + 8, top() + 12, VoidClient.COLORS[VoidClient.color]);
        if (tab == 0) for (int i = 0; i < 225; i++) {
            int x = left() + 100 + i % 15 * 6, y = top() + 30 + i / 15 * 6;
            ctx.fill(x, y, x + 5, y + 5, VoidClient.pixels[i] ? 0xFFFFFFFF : 0xFF222838);
        }
        super.render(ctx, mx, my, delta);
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        double x = click.x() - left() - 100, y = click.y() - top() - 30;
        if (tab == 0 && x >= 0 && y >= 0 && x < 90 && y < 90) {
            VoidClient.pixels[(int) y / 6 * 15 + (int) x / 6] ^= true;
            VoidClient.save();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public boolean shouldPause() { return false; }
}
