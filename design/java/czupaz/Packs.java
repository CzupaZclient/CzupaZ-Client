package czupaz;

import com.google.gson.*;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.concurrent.*;
import net.minecraft.*;

public final class Packs extends class_437 {
  final class_437 parent;
  class_342 input;
  String msg = "Wyszukaj paczkę dla 1.21.11", term = "";
  boolean busy, more;
  List<JsonObject> rows = List.of();
  int page;
  boolean local;
  int material, epoch;
  JsonObject selected;
  PackArt.Sheet sheet;
  final Map<JsonObject, java.awt.image.BufferedImage> icons = new IdentityHashMap<>();
  final Map<java.awt.image.BufferedImage, class_2960> textures = new IdentityHashMap<>();

  void clearTextures() {
    for (var id : textures.values()) field_22787.method_1531().method_4615(id);
    textures.clear();
  }

  public void method_25432() {
    epoch++;
    clearTextures();
  }

  void picture(
      class_332 c, java.awt.image.BufferedImage img, int x, int y, int size, String fallback) {
    if (img == null) {
      c.method_25294(x, y, x + size, y + size, 0xff3d345b);
      label(c, fallback, x + size / 2 - 3, y + size / 2 - 4, size, -1);
      return;
    }
    var id =
        textures.computeIfAbsent(
            img,
            b -> {
              var key = class_2960.method_60655("czupazhud", "sample_" + textures.size());
              var texture = new class_1043("CzupaZ pack", b.getWidth(), b.getHeight(), true);
              var nativeImage = texture.method_4525();
              for (int j = 0; j < b.getHeight(); j++)
                for (int i = 0; i < b.getWidth(); i++)
                  nativeImage.method_61941(i, j, b.getRGB(i, j));
              field_22787.method_1531().method_4616(key, texture);
              texture.method_4524();
              return key;
            });
    c.method_25290(class_10799.field_56883, id, x, y, 0f, 0f, size, size, size, size);
  }

  void loadIcons() {
    int token = ++epoch;
    icons.clear();
    clearTextures();
    var mc = field_22787;
    for (var row : rows)
      CompletableFuture.runAsync(
          () -> {
            try {
              java.awt.image.BufferedImage icon;
              if (row.has("local")) {
                try (var file = new PackArt(Path.of(val(row, "local")))) {
                  icon = file.read("pack.png", false);
                }
              } else {
                if (!row.has("icon_url") || row.get("icon_url").isJsonNull()) return;
                icon = PackArt.decode(get(val(row, "icon_url"), "cdn.modrinth.com"), false);
              }
              mc.execute(
                  () -> {
                    if (epoch == token && icon != null) icons.put(row, icon);
                  });
            } catch (Exception ignored) {
            }
          });
  }

  void disk(int p, String q) {
    var dir = field_22787.method_1479();
    run(
        () -> {
          Files.createDirectories(dir);
          var list = new ArrayList<JsonObject>();
          try (var files = Files.list(dir)) {
            files
                .filter(
                    a ->
                        !Files.isSymbolicLink(a)
                            && (Files.isRegularFile(a)
                                    && a.toString().toLowerCase(Locale.ROOT).endsWith(".zip")
                                || Files.isDirectory(a)
                                    && Files.isRegularFile(a.resolve("pack.mcmeta"))))
                .filter(
                    a ->
                        a.getFileName()
                            .toString()
                            .toLowerCase(Locale.ROOT)
                            .contains(q.toLowerCase(Locale.ROOT)))
                .sorted()
                .skip(4L * p)
                .limit(5)
                .forEach(
                    a -> {
                      var row = new JsonObject();
                      row.addProperty("local", a.toString());
                      row.addProperty("title", a.getFileName().toString());
                      row.addProperty("author", Files.isDirectory(a) ? "Folder" : "ZIP");
                      list.add(row);
                    });
          }
          return () -> {
            local = true;
            term = q;
            input.method_1852(q);
            page = p;
            more = list.size() > 4;
            rows = list.subList(0, Math.min(list.size(), 4));
            loadIcons();
            msg =
                rows.isEmpty()
                    ? "Brak lokalnych paczek."
                    : "Wybierz Podgląd, aby sprawdzić tekstury.";
          };
        });
  }

  void list(int p, String q) {
    if (local) disk(p, q);
    else search(p, q);
  }

  void back() {
    selected = null;
    sheet = null;
    clearTextures();
    msg = "Wybierz paczkę.";
    method_25426();
  }

  void display(JsonObject row, PackArt.Sheet art) {
    selected = row;
    sheet = art;
    material = 0;
    msg = "";
    clearTextures();
  }

  void details(class_332 c, int x, int y, int w, int a, int b) {
    picture(c, sheet.icon() != null ? sheet.icon() : icons.get(selected), x, y, 30, "?");
    label(c, val(selected, "title"), x + 37, y + 4, w - 138, -1);
    label(c, val(selected, "author"), x + 37, y + 18, w - 138, 0xffb3b6c3);
    int cell = (w - 12) / 4;
    String hint = "Fiolet • paczka     Szary • gra";
    for (int i = 0; i < 8; i++) {
      int u = x + (i % 4) * (cell + 4), v = y + 36 + i / 4 * 64;
      var tile = sheet.sets()[material][i];
      boolean over = a >= u && a < u + cell && b >= v && b < v + 60;
      int tone = tile.custom() ? 0xffb99aff : 0xff989eae;
      c.method_25294(u, v, u + cell, v + 60, over ? 0xff343642 : 0xff202329);
      c.method_25294(u, v + 58, u + cell, v + 60, tone);
      picture(c, tile.image(), u + cell / 2 - 18, v + 3, 36, "?");
      String title = PackArt.labels[i];
      label(
          c,
          title,
          u + Math.max(1, (cell - field_22793.method_1727(title)) / 2),
          v + 45,
          cell,
          tone);
      if (over)
        hint =
            title
                + "  /  "
                + (tile.image() == null
                    ? "Brak podglądu"
                    : tile.custom() ? "Tekstura paczki" : "Domyślna tekstura gry");
    }
    label(c, !msg.isEmpty() ? msg : hint, x, y + 173, w, 0xffcbbcff);
  }

  public Packs(class_437 parent) {
    super(t("CzupaZ • Modrinth"));
    this.parent = parent;
  }

  public static void open() {
    var m = class_310.method_1551();
    m.method_1507(new Packs(m.field_1755));
  }

  static class_2561 t(String s) {
    return class_2561.method_43470(s);
  }

  void button(String s, int x, int y, int w, Runnable fn) {
    var b =
        method_37063(
            class_4185
                .method_46430(t(s), btn -> fn.run())
                .method_46434(x, y, w, 20)
                .method_46431());
    b.field_22763 = !busy;
  }

  public void method_25419() {
    if (sheet != null && !busy) {
      back();
      return;
    }
    field_22787.method_1507(parent);
  }

  protected void method_25426() {
    method_37067();
    int w = Math.min(450, field_22789 - 20), x = (field_22789 - w) / 2, y = field_22790 / 2 - 109;
    if (sheet != null) {
      button(
          material == 0 ? "Diament" : "Netheryt",
          x + w - 96,
          y + 5,
          96,
          () -> {
            material = 1 - material;
            msg = "";
            method_25426();
          });
      button("Lista", x, y + 196, 65, this::back);
      if (!local) button("Pobierz", x + 70, y + 196, 83, () -> install(selected, false));
    } else {
      String q = input == null ? term : input.method_1882();
      input = method_37063(new class_342(field_22793, x + 2, y + 18, w - 81, 18, t("Szukaj")));
      input.method_1852(q);
      button(
          local ? "Modrinth" : "Lokalne",
          x + w - 81,
          y - 6,
          81,
          () -> {
            if (local) {
              input.method_1852("");
              search(0, "");
            } else disk(0, "");
          });
      button("Szukaj", x + w - 74, y + 17, 74, () -> list(0, input.method_1882()));
      for (int i = 0; i < rows.size(); i++) {
        var row = rows.get(i);
        button(
            "Podgląd", x + w - (local ? 68 : 136), y + 45 + i * 31, 65, () -> install(row, true));
        if (!local) button("Pobierz", x + w - 68, y + 45 + i * 31, 65, () -> install(row, false));
      }
      if (page > 0) button("<", x, y + 196, 24, () -> list(page - 1, term));
      if (more) button(">", x + 54, y + 196, 24, () -> list(page + 1, term));
    }
    button(
        "Moje paczki",
        x + w - 139,
        y + 196,
        86,
        () -> {
          var mc = field_22787;
          var m = mc.method_1520();
          m.method_14445();
          mc.method_1507(
              new class_5375(
                  m,
                  v -> {
                    mc.field_1690.method_49598(v);
                    mc.method_1507(this);
                  },
                  mc.method_1479(),
                  t("Paczki zasobów")));
        });
    button("Wróć", x + w - 49, y + 196, 49, () -> field_22787.method_1507(parent));
  }

  public boolean method_25404(class_11908 e) {
    if (sheet == null
        && !busy
        && (e.comp_4795() == 257 || e.comp_4795() == 335)
        && input.method_25370()) {
      list(0, input.method_1882());
      return true;
    }
    return super.method_25404(e);
  }

  void label(class_332 c, String s, int x, int y, int w, int color) {
    c.method_25303(field_22793, field_22793.method_27523(s, w), x, y, color);
  }

  public void method_25394(class_332 c, int a, int b, float f) {
    int w = Math.min(450, field_22789 - 20), x = (field_22789 - w) / 2, y = field_22790 / 2 - 109;
    c.method_25294(x - 8, y - 7, x + w + 8, y + 223, 0xf5101114);
    if (sheet != null) {
      details(c, x, y, w, a, b);
      super.method_25394(c, a, b, f);
      return;
    }
    label(c, local ? "CZUPAZ   /   LOKALNE" : "CZUPAZ   /   MODRINTH", x, y, w - 86, 0xffbcafff);
    for (int i = 0; i < rows.size(); i++) {
      var r = rows.get(i);
      int l = y + 42 + i * 31;
      c.method_25294(x, l, x + w, l + 27, 0xff202329);
      picture(c, icons.get(r), x + 3, l + 2, 23, val(r, "title").substring(0, 1));
      label(c, val(r, "title"), x + 31, l + 4, w - (local ? 104 : 171), -1);
      label(c, val(r, "author"), x + 31, l + 15, w - (local ? 104 : 171), 0xffaaaabc);
    }
    label(c, msg, x, y + 173, w, 0xffbcafff);
    label(c, "" + (page + 1), x + 30, y + 202, 24, -1);
    super.method_25394(c, a, b, f);
  }

  static String val(JsonObject obj, String k) {
    return obj.get(k).getAsString();
  }

  static String enc(String s) {
    return URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
  }

  static InputStream get(String url, String host) throws Exception {
    var u = URI.create(url);
    if (!"https".equals(u.getScheme()) || !host.equals(u.getHost()) || u.getPort() != -1)
      throw new IOException();
    var h = (HttpURLConnection) u.toURL().openConnection();
    h.setInstanceFollowRedirects(false);
    h.setConnectTimeout(12000);
    h.setReadTimeout(20000);
    h.setRequestProperty("User-Agent", "CzupaZClient/2.2.3 (Fabric)");
    if (h.getResponseCode() != 200) throw new IOException();
    return h.getInputStream();
  }

  static JsonElement api(String route) throws Exception {
    try (var s = get("https://api.modrinth.com/v2/" + route, "api.modrinth.com")) {
      return JsonParser.parseString(
          new String(s.readNBytes(8388608), java.nio.charset.StandardCharsets.UTF_8));
    }
  }

  void run(Callable<Runnable> job) {
    if (busy) return;
    busy = true;
    msg = "Wczytywanie…";
    method_25426();
    var mc = field_22787;
    CompletableFuture.runAsync(
        () -> {
          try {
            Runnable commit = job.call();
            mc.execute(() -> finish(commit));
          } catch (Exception e) {
            mc.execute(() -> finish(() -> msg = "Błąd połączenia lub pliku. Spróbuj ponownie."));
          }
        });
  }

  void finish(Runnable r) {
    busy = false;
    r.run();
    if (field_22787.field_1755 == this) method_25426();
  }

  void search(int p, String q) {
    run(
        () -> {
          var hits =
              api("search?limit=5&offset="
                      + (4 * p)
                      + "&query="
                      + enc(q)
                      + "&facets="
                      + enc("[[\"project_type:resourcepack\"],[\"versions:1.21.11\"]]"))
                  .getAsJsonObject()
                  .getAsJsonArray("hits");
          var list = new ArrayList<JsonObject>();
          for (var e : hits) if (list.size() < 4) list.add(e.getAsJsonObject());
          return () -> {
            term = q;
            page = p;
            local = false;
            rows = list;
            loadIcons();
            more = hits.size() > 4;
            msg = list.isEmpty() ? "Brak wyników" : "Po pobraniu wybierz Moje paczki.";
          };
        });
  }

  Runnable show(JsonObject row, Path path) throws IOException {
    try (var art = new PackArt(path)) {
      var data = art.sheet();
      return () -> display(row, data);
    }
  }

  void install(JsonObject row, boolean preview) {
    Path dir = field_22787.method_1479();
    run(
        () -> {
          if (row.has("local")) return show(row, Path.of(val(row, "local")));
          String id = val(row, "project_id");
          if (!id.matches("[A-Za-z0-9]+")) throw new IOException();
          for (var e :
              api("project/"
                      + id
                      + "/version?game_versions="
                      + enc("[\"1.21.11\"]")
                      + "&include_changelog=false")
                  .getAsJsonArray()) {
            var v = e.getAsJsonObject();
            for (var item : v.getAsJsonArray("files")) {
              var file = item.getAsJsonObject();
              if (!file.get("primary").getAsBoolean() || !val(file, "filename").endsWith(".zip"))
                continue;
              String name =
                  val(row, "title")
                      .replaceAll("[^A-Za-z0-9_-]", "_")
                      .replaceAll("^(.{48}).*", "$1");
              String hash = val(file.getAsJsonObject("hashes"), "sha512");
              if (!hash.matches("[a-f0-9]{128}")) throw new IOException();
              Files.createDirectories(dir);
              Path out = dir.resolve("CZ-" + name + "-" + hash.substring(0, 12) + ".zip");
              if (Files.exists(out)) {
                if (preview) return show(row, out);
                return () -> msg = "Plik już istnieje. Otwórz Moje paczki.";
              }
              Path temp = Files.createTempFile(dir, "cz-", ".part");
              try {
                var md = MessageDigest.getInstance("SHA-512");
                try (var in = get(val(file, "url"), "cdn.modrinth.com");
                    var os = Files.newOutputStream(temp)) {
                  byte[] buf = new byte[65536];
                  int n, total = 0;
                  while ((n = in.read(buf)) != -1) {
                    if ((total += n) > 134217728) throw new IOException();
                    md.update(buf, 0, n);
                    os.write(buf, 0, n);
                  }
                }
                if (!HexFormat.of().formatHex(md.digest()).equals(hash)) throw new IOException();
                try (var z = new java.util.zip.ZipFile(temp.toFile())) {
                  if (z.getEntry("pack.mcmeta") == null) throw new IOException();
                }
                if (preview) return show(row, temp);
                Files.move(temp, out);
                return () -> msg = "Pobrano. Włącz w Moje paczki.";
              } finally {
                Files.deleteIfExists(temp);
              }
            }
          }
          return () -> msg = "Brak zgodnej paczki ZIP.";
        });
  }
}
