package voidclient;

import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.io.*;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.TreeMap;

// Solo Windows: lee el título de la ventana de la app de Spotify
public class Music {
    public static boolean on = true;
    private static volatile String song = "";
    private static volatile boolean playing;
    private static volatile long elapsed;
    private static volatile TreeMap<Long, String> lines = new TreeMap<>();

    public static void start() {
        if (!System.getProperty("os.name").startsWith("Windows")) return;
        Thread t = new Thread(Music::run, "void-music");
        t.setDaemon(true);
        t.start();
    }

    private static void run() {
        String script = "[Console]::OutputEncoding=[Text.Encoding]::UTF8; while($true){"
            + "$p=Get-Process Spotify -ErrorAction SilentlyContinue | Where-Object {$_.MainWindowTitle};"
            + "if($p){@($p)[0].MainWindowTitle}else{'-'}; Start-Sleep -Seconds 1}";
        try {
            Process ps = new ProcessBuilder("powershell", "-NoProfile", "-Command", script).start();
            Runtime.getRuntime().addShutdownHook(new Thread(ps::destroy));
            var in = new BufferedReader(new InputStreamReader(ps.getInputStream(), StandardCharsets.UTF_8));
            long last = System.currentTimeMillis();
            String title;
            while ((title = in.readLine()) != null) {
                long now = System.currentTimeMillis();
                if (playing) elapsed += now - last;
                last = now;
                playing = title.contains(" - ");
                if (playing && !title.equals(song)) {
                    song = title;
                    elapsed = 0;
                    lines = new TreeMap<>();
                    if (on) lyrics(title);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private static void lyrics(String title) {
        try {
            String[] p = title.split(" - ", 2);
            String url = "https://lrclib.net/api/get?artist_name=" + URLEncoder.encode(p[0].split(",")[0], StandardCharsets.UTF_8)
                + "&track_name=" + URLEncoder.encode(p[1], StandardCharsets.UTF_8);
            var request = HttpRequest.newBuilder(URI.create(url)).header("User-Agent", "VoidClient/1.0")
                .timeout(java.time.Duration.ofSeconds(8)).build();
            var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) return;
            var synced = JsonParser.parseString(response.body()).getAsJsonObject().get("syncedLyrics");
            if (synced == null || synced.isJsonNull()) return;
            var map = new TreeMap<Long, String>();
            var pattern = java.util.regex.Pattern.compile("\\[(\\d+):(\\d+\\.\\d+)\\](.*)");
            for (String line : synced.getAsString().split("\n")) {
                var m = pattern.matcher(line);
                if (m.matches()) map.put(Long.parseLong(m.group(1)) * 60000
                    + (long) (Double.parseDouble(m.group(2)) * 1000), m.group(3).trim());
            }
            lines = map;
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void draw(DrawContext ctx) {
        if (!on || song.isEmpty()) return;
        var font = MinecraftClient.getInstance().textRenderer;
        int x = ctx.getScaledWindowWidth() / 2;
        ctx.drawCenteredTextWithShadow(font, (playing ? "> " : "|| ") + song, x, 6, VoidClient.COLORS[VoidClient.color]);
        var line = lines.floorEntry(elapsed);
        if (line != null) ctx.drawCenteredTextWithShadow(font, line.getValue(), x, 18, 0xFFFFFFFF);
    }
}
