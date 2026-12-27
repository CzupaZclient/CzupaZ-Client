package czupaz;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public abstract class Panel {
  boolean flatLight() {
    return opts[93] != 0 && opacity[93] >= 100;
  }

  public float lightBoost(float old) {
    return opts[93] == 0 ? old : Math.max(old, opacity[93] * .01f);
  }

  public float lowerFire(float old) {
    return opts[94] == 0 ? old : old - opacity[94] * .003f;
  }

  abstract boolean key(int k);

  abstract boolean mouse(int k);

  abstract void text(String s, int x, int y, int c);

  abstract void rect(int x, int y, int w, int h, int c);

  abstract int width(String s);

  abstract void sample();

  abstract void screen(boolean open);

  static final String[] names =
      ("FPS|Lewy CPS|Pozycja XYZ|Klawisze WASD|Zegar|Czas sesji|Kolor|Róg startowy|Prawy"
           + " CPS|Ping|Gracze online|Nick|Zdrowie|Pancerz|Głód|Nasycenie|Tlen|Poziom XP|Postęp"
           + " XP|Przedmiot|Trwałość|Liczba w ręce|Slot|Kierunek|Obrót|Nachylenie|Prędkość|Ruch"
           + " pionowy|Dystans|Koord. Nether|Chunk|Czas"
           + " świata|Dzień|Pogoda|Sprint|Skradanie|Woda|Ogień|Mało życia|Mało jedzenia|Zużycie"
           + " narzędzia|Pamięć RAM|Wykres FPS|Rekord FPS|Średnia FPS|Stoper (J)|Kliknięcia|LPM i"
           + " PPM|Skok|Celownik|Freelook (Alt)|Punkt (H)|Viewmodel|Czas klatki|Zużycie"
           + " RAM|Skoki|Szczyt CPS|Sesja · km/h|Czas do nocy|Pozycja w chunku|Dystans od"
           + " zera|Alert pingu|Alarm FPS|Panorama (F6)|Kompas HUD|AFK Timer|Limit wysokości|CPS L"
           + " / P|Kąty widoku|PvP Info|Utrata HP|Granica chunka|Namiar (H)|Zoom|Licznik"
           + " przedmiotu|Totemy|Mikstury|Perły|Złote jabłka|Strzały|Adres serwera|Dystans do"
           + " celu|Efekty|Player Tracker|Gotowość ataku|Tarcza|Wskazany blok|Poziom"
           + " światła|Elytra|Watermark|Wolne sloty|Odnowienie|Sesja|Fullbright|Low Fire|Podgląd"
           + " shulkera|Clean F3|Rakiety|Bloki|Jedzenie|Shulkery|Wymiar|Bez chmur|Bez opadów|Bez"
           + " cieni postaci|Proste światło|Mniej cząstek|Zasięg przedmiotów|Zasięg cząstek|Bez"
           + " rozmycia|Proste niebo|Bez winiety")
          .split("\\|");
  final int[] theme = {0xff74f6c0, 0xff7acaff, 0xffe6a3ff, 0xffffb36a};
  static final int white = 0xfff3f6ff, muted = 0xffa4afc8;
  final int[] opts = new int[112], px = new int[112], py = new int[112], history = new int[48];
  final String[] values = new String[112];
  final File file = new File("czupaz-hud.properties");
  boolean edit, left, shift, jHeld, hHeld, lc, rc, mark;
  int tab, drag = -1, dx, dy, fps, frames, best, total, clicks;
  long start = System.nanoTime(), last = start, updated, watch, elapsed, prev;
  final ArrayDeque<Long> lq = new ArrayDeque<Long>(), rq = new ArrayDeque<Long>();
  final SimpleDateFormat clock = new SimpleDateFormat("HH:mm");
  double X, Y, Z, oldX, oldY, oldZ, dist, speed, vs, mx, my, mz;
  float yaw, pitch, hp, full, sat, progress;
  int armor, food, air, level, leftLife, maxLife, count, slot, ping, players;
  long ticks;
  boolean rain, sprinting, sneak, water, burn;
  String name = "", hand = "";

  void push(int x, int y, float z) {}

  void pop() {}

  int selected = -1;
  boolean right;
  int[] style = new int[112],
      size = new int[112],
      alpha = new int[112],
      label = new int[112],
      snap = new int[112],
      motion = new int[112],
      rate = new int[112];
  int[][] props = {style, size, alpha, label, snap, motion, rate};
  String[] ids = {"style", "size", "alpha", "label", "snap", "motion", "rate"};
  int[] limits = {5, 6, 5, 2, 3, 2, 5};
  float[] zoom = {1, 1.15f, 1.3f, 1.5f, 1.75f, .85f},
      hover = new float[112],
      toggle = new float[112];
  long anim, openedAt;

  float sensitivity() {
    return sense * .0015f;
  }

  int[] hsv = {170, 65, 98, 220, 51, 100};
  boolean customColors;
  int stop;

  int studio(int i) {
    if (!customColors) return i == 0 ? theme[0] : gradientEnd;
    int k = i * 3;
    return mix(
        java.awt.Color.HSBtoRGB(hsv[k] / 360f, hsv[k + 1] / 100f, hsv[k + 2] / 100f),
        0xffffffff,
        .15f);
  }

  int color(int n) {
    if (cfg.tint[n] != 0) return cfg.tint[n];
    if (cfg.accent != 0 && style[n] == 0) return cfg.accent;
    return style[n] == 0 && opts[6] == 0
        ? mix(studio(0), studio(1), (n % 7) / 6f)
        : theme[style[n] == 0 ? opts[6] : style[n] - 1];
  }

  int mix(int a, int b, float f) {
    int c = 0xff000000;
    for (int i = 0; i < 24; i += 8)
      c |= Math.round(((a >>> i) & 255) * (1 - f) + ((b >>> i) & 255) * f) << i;
    return c;
  }

  void card(int x, int y, int w, int h, int c) {
    int r = Math.min(w, h) >= 14 ? 4 : Math.min(2, Math.min(w, h) / 2);
    if (r < 2) {
      rect(x, y, w, h, c);
      return;
    }
    int soft = (c & 0xffffff) | (((c >>> 24) / 2) << 24);
    for (int i = 0; i < r; i++) {
      int dx = r == 4 ? (i == 0 ? 3 : i == 1 ? 2 : 1) : 2 - i;
      for (int k = 0; k < 2; k++) {
        int yy = y + (k == 0 ? i : h - i - 1);
        if (w > dx * 2) rect(x + dx, yy, w - 2 * dx, 1, c);
        if (i == 0) {
          rect(x + dx - 1, yy, 1, 1, soft);
          rect(x + w - dx, yy, 1, 1, soft);
        }
      }
    }
    if (h > r * 2) rect(x, y + r, w, h - 2 * r, c);
  }

  final int[] scale = new int[112], opacity = new int[112], view = {50, 50, 50};
  int sense = 100, slider = -1;
  boolean resetHeld;

  int[] angles = {0, 0, 0}, stretch = {100, 100, 100}, off = {0, 0, 0};
  int offScale = 100, swingTime = 310;
  boolean independent;

  float offset(int axis) {
    return (view[axis] - 50) * .008f + shift(axis);
  }

  static int read(Properties p, String name, int min, int max, int fallback) {
    try {
      return Math.max(min, Math.min(max, Integer.parseInt(p.getProperty(name, "" + fallback))));
    } catch (Exception e) {
      return fallback;
    }
  }

  int gradientEnd = 0xff70bcff, highCps, jumps;
  boolean jumping, activeOnly;
  int[] shown = new int[112];
  float indicator;
  final String[] groups = {"Pomiary", "Postać", "Świat", "Stan", "Sprzęt", "Plus", "Widok", "Gra"};

  Panel() {
    File themeFile = new File("czupaz-theme.txt");
    if (themeFile.isFile())
      try (BufferedReader reader = new BufferedReader(new FileReader(themeFile))) {
        theme[0] = 0xff000000 | Integer.parseInt(reader.readLine(), 16);
        gradientEnd = 0xff000000 | Integer.parseInt(reader.readLine(), 16);
      } catch (Exception ignored) {
      }

    opts[95] = opts[96] = 1;
    Arrays.fill(scale, 100);
    Arrays.fill(opacity, 78);
    opacity[49] = opacity[93] = 100;
    opacity[94] = 65;
    opts[0] = opts[50] = opts[63] = opts[73] = 1;
    Arrays.fill(px, -1);
    Arrays.fill(py, -1);
    try {
      if (file.isFile())
        try (FileReader in = new FileReader(file)) {
          Properties p = new Properties();
          p.load(in);
          apply(p);
        }
    } catch (Exception ignored) {
    }
  }

  final Settings cfg = new Settings();

  void apply(Properties p) {
    cfg.load(p);
    for (int j = 0; j < 3; j++) {
      angles[j] = read(p, "angle" + j, -180, 180, 0);
      stretch[j] = read(p, "stretch" + j, 10, 250, 100);
      off[j] = read(p, "off" + j, -125, 125, 0);
    }
    offScale = read(p, "offScale", 5, 250, 100);
    swingTime = read(p, "swingTime", 60, 900, 310);
    independent = read(p, "independent", 0, 1, 0) == 1;
    zoomKey = read(p, "bind0", 0, 3, 0);
    smooth = read(p, "smooth0", 0, 300, 120);
    for (int k = 0; k < aim.length; k++) aim[k] = read(p, "aim" + k, 0, maxAim[k], aim[k]);
    lens = read(p, "lens0", 2, 8, 3);
    orbit = read(p, "orbit0", 5, 160, 32);
    ceiling = read(p, "height0", 1, 512, 320);
    mouseModel = read(p, "model0", 0, 2, 0);
    lamp = read(p, "lamp0", 0, 2, 0);
    glint = read(p, "glint0", 0, 2, 0);
    swing = read(p, "swing0", 0, 3, 0);
    strength = read(p, "strength0", 0, 100, 65);
    customColors = read(p, "custom0", 0, 1, 0) == 1;
    for (int z = 0; z < 6; z++) hsv[z] = read(p, "hsv" + z, 0, z % 3 == 0 ? 360 : 100, hsv[z]);
    for (int i = 0; i < 112; i++) {
      opts[i] =
          Math.floorMod(
              Integer.parseInt(p.getProperty("item" + i, "" + opts[i])), i == 6 || i == 7 ? 4 : 2);
      for (int k = 0; k < props.length; k++)
        props[k][i] = Math.floorMod(Integer.parseInt(p.getProperty(ids[k] + i, "0")), limits[k]);
      scale[i] =
          read(
              p,
              "scale" + i,
              i == 52 ? 5 : 50,
              i == 52 ? 250 : 200,
              Math.round(zoom[size[i]] * 100));
      opacity[i] =
          read(
              p,
              "opacity" + i,
              0,
              100,
              i == 93 ? 100 : i == 94 ? 65 : new int[] {78, 96, 51, 25, 0}[alpha[i]]);
      if (i == 50) sense = read(p, "sense0", 25, 200, new int[] {100, 133, 167, 47, 73}[rate[50]]);
      if (i < 3) view[i] = read(p, "view" + i, -75, 175, 50);
      px[i] = Integer.parseInt(p.getProperty("x" + i, "-1"));
      py[i] = Integer.parseInt(p.getProperty("y" + i, "-1"));
    }
  }

  void save() {
    cfg.store(this);
  }

  Properties snapshot() {
    Properties p = new Properties();
    cfg.write(p);
    for (int j = 0; j < 3; j++) {
      p.setProperty("angle" + j, "" + angles[j]);
      p.setProperty("stretch" + j, "" + stretch[j]);
      p.setProperty("off" + j, "" + off[j]);
    }
    p.setProperty("independent", independent ? "1" : "0");
    p.setProperty("offScale", "" + offScale);
    p.setProperty("swingTime", "" + swingTime);
    p.setProperty("bind0", "" + zoomKey);
    p.setProperty("smooth0", "" + smooth);
    for (int k = 0; k < aim.length; k++) p.setProperty("aim" + k, "" + aim[k]);
    p.setProperty("lens0", "" + lens);
    p.setProperty("orbit0", "" + orbit);
    p.setProperty("height0", "" + ceiling);
    p.setProperty("model0", "" + mouseModel);
    p.setProperty("lamp0", "" + lamp);
    p.setProperty("glint0", "" + glint);
    p.setProperty("swing0", "" + swing);
    p.setProperty("strength0", "" + strength);
    p.setProperty("custom0", customColors ? "1" : "0");
    for (int z = 0; z < 6; z++) p.setProperty("hsv" + z, "" + hsv[z]);
    for (int i = 0; i < 112; i++) {
      for (int k = 0; k < props.length; k++)
        if (props[k][i] != 0) p.setProperty(ids[k] + i, "" + props[k][i]);
      if (i < 3) p.setProperty("view" + i, "" + view[i]);
      if (i == 50) p.setProperty("sense0", "" + sense);
      p.setProperty("scale" + i, "" + scale[i]);
      p.setProperty("opacity" + i, "" + opacity[i]);
      p.setProperty("item" + i, "" + opts[i]);
      if (px[i] >= 0) {
        p.setProperty("x" + i, "" + px[i]);
        p.setProperty("y" + i, "" + py[i]);
      }
    }
    return p;
  }

  static boolean module(int n) {
    return n != 6 && n != 7;
  }

  static String dec(double d) {
    return "" + Math.round(d * 10) / 10.0;
  }

  static String time(long seconds) {
    return seconds / 60 + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
  }

  static String direction(float y) {
    return new String[] {"S", "SW", "W", "NW", "N", "NE", "E", "SE"}
        [Math.floorMod(Math.round(y / 45), 8)];
  }

  static int clamp(int x, int hi) {
    return Math.max(0, Math.min(x, hi));
  }

  void clicks(ArrayDeque<Long> list, long now, boolean add) {
    if (add) list.addLast(now);
    while (!list.isEmpty() && now - list.peekFirst() > 1000000000L) list.removeFirst();
  }

  void update(boolean opened) {
    long now = System.nanoTime();
    frames++;
    total++;
    if (now - last >= 1000000000L) {
      fps = (int) Math.round(frames * 1e9 / (now - last));
      frames = 0;
      last = now;
      best = Math.max(best, fps);
      System.arraycopy(history, 1, history, 0, 47);
      history[47] = fps;
    }
    boolean l = mouse(0), r = mouse(1);
    if (!opened && l && !lc) {
      clicks++;
      attacked = now;
    }
    clicks(lq, now, !opened && l && !lc);
    clicks(rq, now, !opened && r && !rc);
    lc = l;
    rc = r;
    boolean j = key(9), h = key(10);
    if (!opened && opts[45] > 0 && j && !jHeld) {
      if (watch == 0) watch = now - elapsed;
      else {
        elapsed = now - watch;
        watch = 0;
      }
    }
    if (!opened && (opts[51] > 0 || opts[72] > 0) && h && !hHeld) {
      sample();
      mx = X;
      my = Y;
      mz = Z;
      mark = true;
    }
    jHeld = j;
    hHeld = h;
    boolean jump = key(8);
    if (jump && !jumping && !opened) jumps++;
    jumping = jump;
    highCps = Math.max(highCps, lq.size());
    if (l || r || jump || opened || key(4) || key(5) || key(6) || key(7)) activity = now;
    if (now - updated < 85000000L) return;
    updated = now;
    float before = yaw, up = pitch, health = hp;
    sample();
    if (l
        || r
        || jump
        || before != yaw
        || up != pitch
        || oldX != X
        || oldY != Y
        || oldZ != Z
        || opened) activity = now;
    if (health > hp) {
      lost = health - hp;
      hurt = now;
    }
    if (prev > 0) {
      double dt = (now - prev) * 1e-9, delta = Math.hypot(X - oldX, Z - oldZ);
      speed = delta / dt;
      vs = (Y - oldY) / dt;
      if (dt < 2 && delta < 16) dist += delta;
    }
    prev = now;
    oldX = X;
    oldY = Y;
    oldZ = Z;
    int x = (int) Math.floor(X), y = (int) Math.floor(Y), z = (int) Math.floor(Z);
    String[] v = values;
    v[0] = fps + " FPS";
    v[1] = lq.size() + " CPS";
    v[2] = "XYZ " + x + " " + y + " " + z;
    v[4] = clock.format(new Date());
    v[5] = "Sesja " + time((now - start) / 1000000000L);
    v[8] = rq.size() + " PPM/s";
    v[9] = ping < 0 ? "Ping —" : ping + " ms";
    v[10] = "Online " + players;
    v[11] = name;
    v[12] = dec(hp) + " / " + dec(full) + " HP";
    v[13] = "Pancerz " + armor;
    v[14] = "Głód " + food + "/20";
    v[15] = "Nasycenie " + dec(sat);
    v[16] = "Tlen " + Math.max(0, air / 20) + " s";
    v[17] = "Poziom " + level;
    v[18] = "XP " + Math.round(progress * 100) + "%";
    v[19] = hand.length() > 24 ? hand.substring(0, 23) + "…" : hand;
    v[20] = maxLife == 0 ? "Trwałość -" : "Trwałość " + leftLife + "/" + maxLife;
    v[21] = "W ręce " + count;
    v[22] = "Slot " + (slot + 1);
    v[23] = direction(yaw);
    v[24] = "Yaw " + dec(yaw % 360);
    v[25] = "Pitch " + dec(pitch);
    v[26] = dec(speed) + " m/s";
    v[27] = "Y " + dec(vs) + " m/s";
    v[28] = "Dystans " + dec(dist) + " m";
    v[29] = "X/Z ÷8 " + (x >> 3) + " " + (z >> 3);
    v[30] = "Chunk " + (x >> 4) + " " + (z >> 4);
    v[31] = "MC " + time(((ticks + 6000) % 24000) * 60 / 1000);
    v[32] = "Dzień " + (ticks / 24000);
    v[33] = rain ? "Deszcz" : "Pogodnie";
    v[34] = sprinting ? "Sprint" : null;
    v[35] = sneak ? "Skradanie" : null;
    v[36] = water ? "W wodzie" : null;
    v[37] = burn ? "Ogień!" : null;
    v[38] = hp <= 6 ? "Mało życia!" : null;
    v[39] = food <= 6 ? "Zjedz coś" : null;
    equipment(0, hand, leftLife, maxLife);
    v[40] = null;
    int worst = cfg.warning + 1;
    for (int i = 0; i < 5; i++)
      if (gear[i] != null && percent[i] < worst) {
        worst = percent[i];
        v[40] = gear[i] + " " + worst + "%!";
      }
    Runtime rt = Runtime.getRuntime();
    v[41] = "RAM " + ((rt.totalMemory() - rt.freeMemory()) >> 20) + " MB";
    v[43] = "Max " + best + " FPS";
    v[44] = "Śr. " + (int) (total * 1e9 / Math.max(1, now - start)) + " FPS";
    v[45] = "J " + time((watch == 0 ? elapsed : now - watch) / 1000000000L);
    v[46] = "Kliknięcia " + clicks;
    v[51] =
        mark
            ? "Punkt "
                + dec(Math.sqrt((mx - X) * (mx - X) + (mz - Z) * (mz - Z) + (my - Y) * (my - Y)))
                + " m"
            : Desk.key(cfg.bind[4]) + " • ustaw punkt";
    v[53] = fps == 0 ? "— ms" : dec(1000.0 / fps) + " ms / kl.";
    v[54] =
        "RAM " + Math.round(100.0 * (rt.totalMemory() - rt.freeMemory()) / rt.maxMemory()) + "%";
    v[55] = "Spacja " + jumps;
    v[56] = "Max " + highCps + " CPS";
    v[57] = dec(speed * 3.6) + " km/h";
    long tod = Math.floorMod(ticks, 24000L);
    v[58] =
        tod >= 13000 ? "Świt za " + time((24000 - tod) / 20) : "Noc za " + time((13000 - tod) / 20);
    v[59] = "Chunk X " + (x & 15) + " Z " + (z & 15);
    v[60] = "Od 0,0: " + Math.round(Math.hypot(X, Z)) + " m";
    v[61] = ping >= 150 ? "Ping " + ping + " ms!" : null;
    v[62] = fps > 0 && fps < 45 ? "Niskie FPS: " + fps : null;
    v[64] = "";
    v[65] = "AFK " + time((now - activity) / 1000000000L);
    v[66] = "Y " + y + " / " + ceiling + "   Δ " + (ceiling - y);
    v[67] = lq.size() + " | " + rq.size() + " CPS";
    v[68] = "Yaw " + dec(yaw % 360) + "°   Pitch " + dec(pitch) + "°";
    v[69] = dec(hp) + " HP   " + armor + " DEF" + (ping < 0 ? "" : "   " + ping + " ms");
    v[70] = now - hurt < 2200000000L && lost > 0 ? "−" + dec(lost) + " HP" : null;
    v[71] =
        "Do granicy  X "
            + (-Math.sin(Math.toRadians(yaw)) < 0 ? (x & 15) + 1 : 16 - (x & 15))
            + "   Z "
            + (Math.cos(Math.toRadians(yaw)) < 0 ? (z & 15) + 1 : 16 - (z & 15));
    int rel =
        Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(X - mx, mz - Z)) - yaw) + 180, 360)
            - 180;
    v[72] =
        !mark
            ? Desk.key(cfg.bind[4]) + " • ustaw punkt"
            : Math.abs(rel) < 4 ? "↑ prosto" : (rel < 0 ? "← " : "→ ") + Math.abs(rel) + "°";
  }

  void draw(int w, int h) {
    boolean s = key(0);
    if (s && !shift) {
      splash = true;
      selected = slider = -1;
      right = true;
      openedAt = anim = System.nanoTime();
      left = true;
      edit = false;
      drag = -1;
      screen(true);
    }
    shift = s;
    update(false);
    widgets(w, h, false, 0, 0, false);
  }

  boolean inside(int x, int y, int w, int h, int a, int b) {
    return a >= x && a < x + w && b >= y && b < y + h;
  }

  void plain(String s, int x, int y, int c) {
    text(s, x, y, c);
  }

  boolean inGame() {
    return true;
  }

  void tracker() {
    text("Player Tracker", 5, 5, white);
  }

  int[] bx = new int[112], by = new int[112], bw = new int[112], bh = new int[112];
  int hoverId = -1, grabX, grabY;
  boolean resize, gridOn, magnet = true;

  record Layout(int[] x, int[] y, int[] z) {}

  ArrayDeque<Layout> undo = new ArrayDeque<>(), redo = new ArrayDeque<>();

  Layout layout() {
    return new Layout(px.clone(), py.clone(), scale.clone());
  }

  void checkpoint() {
    if (undo.size() >= 30) undo.removeFirst();
    undo.add(layout());
    redo.clear();
  }

  void history(boolean back) {
    var src = back ? undo : redo;
    if (src.isEmpty()) return;
    (back ? redo : undo).add(layout());
    Layout l = src.removeLast();
    System.arraycopy(l.x, 0, px, 0, 112);
    System.arraycopy(l.y, 0, py, 0, 112);
    System.arraycopy(l.z, 0, scale, 0, 112);
    save();
  }

  static double bearing(double dx, double dz, double yaw) {
    return Math.toRadians(Math.toDegrees(Math.atan2(-dx, dz)) - yaw);
  }

  void arrow(int x, int y, double dx, double dz, int c) {
    if (Math.hypot(dx, dz) < .75) {
      rect(x - 1, y - 1, 3, 3, c);
      return;
    }
    double a = bearing(dx, dz, yaw), cs = Math.cos(a), sn = Math.sin(a);
    for (int i = -5; i <= 5; i++) {
      double u = i * sn, v = -i * cs;
      rect(x + (int) Math.round(u), y + (int) Math.round(v), 2, 2, c);
      if (i >= 1)
        for (int side : new int[] {-1, 1}) {
          double t = (5 - i) * side;
          rect(x + (int) Math.round(u + t * cs), y + (int) Math.round(v + t * sn), 2, 2, c);
        }
    }
  }

  void widgets(int w, int h, boolean editing, int a, int b, boolean hit) {
    int autoX = 5, autoY = 5, maxW = 0;
    for (int n = 0; n < 112; n++) {
      if (n == 49) {
        if (editing && opts[49] > 0) reticle(w / 2, h / 2);
        continue;
      }
      if (opts[n] == 0
          || !module(n)
          || n == 50
          || n == 52
          || n == 63
          || n == 73
          || n >= 102
          || (n >= 93 && n <= 96)) continue;
      int col = color(n);
      if (Frost.streamer && (n==2||n==11||n==29||n==30||n==51||n==59||n==60||n==66||n==71||n==72||n==80||n==83)) continue;
      String s = values[n];
      if (s == null && editing) s = names[n];
      boolean keys = n == 3 || n == 47 || n == 48;
      if (s == null && !keys && n != 42 && n != 49) continue;
      int
          len =
              n == 3
                  ? 68
                  : n == 47
                      ? 48
                      : n == 48 ? 42 : n == 42 ? 100 : n == 49 ? 13 : Math.min(w, width(s) + 11),
          high = n == 42 ? 28 : 15;
      boolean pointer = n == 60 || (n == 51 && mark);
      if (pointer) len += 16;
      if (n == 64) {
        len = 151;
        high = 22;
      }
      if (n == 3) {
        len = 64;
        high = 42;
      }
      if (n == 47) {
        len = 64;
        high = mouseModel == 0 ? 49 : mouseModel == 1 ? 67 : 20;
      }
      if (n == 48) len = 64;
      if (n == 83) {
        len = 128;
        high = 16 * Math.max(1, cfg.tracked().length) + 6;
      }
      if (n == 20) {
        int rows = 0;
        len = 104;
        for (int i = 0; i < 5; i++)
          if (gear[i] != null) {
            rows++;
            len = Math.max(len, width(gear[i]) + 46);
          }
        high = Math.max(1, rows) * 17 + 4;
      }
      float scale = this.scale[n] * .01f;
      int ww = Math.round(len * scale),
          hh = Math.round(high * scale),
          aw = Math.max(0, w - ww),
          ah = Math.max(0, h - hh);
      if (autoY + hh > h) {
        autoY = 5;
        autoX += maxW + 4;
        maxW = 0;
      }
      int x = px[n] >= 0 ? px[n] * aw / 10000 : (opts[7] % 2 == 0 ? autoX : aw - autoX);
      int y = py[n] >= 0 ? py[n] * ah / 10000 : (opts[7] < 2 ? autoY : ah - autoY);
      if (n == 64 && px[n] < 0) {
        x = aw / 2;
        y = 6;
      } else if (px[n] < 0) {
        autoY += hh + 3;
        maxW = Math.max(maxW, ww);
      }
      x = clamp(x, aw);
      y = clamp(y, ah);
      if (n == 83) {
        len = 128;
        high = 16 * Math.max(1, cfg.tracked().length) + 6;
        ww = Math.round(len * scale);
        hh = Math.round(high * scale);
        aw = Math.max(0, w - ww);
        ah = Math.max(0, h - hh);
        x = clamp(px[n] < 0 ? x : px[n] * aw / 10000, aw);
        y = clamp(py[n] < 0 ? y : py[n] * ah / 10000, ah);
      }
      if (editing) {
        boolean hot = inside(x, y, ww, hh, a, b);
        int c = cfg.lock[n] ? 0xffeea55a : hot ? 0xffffffff : 0x888b5cf6;
        rect(x, y, ww, 1, c);
        rect(x, y + hh - 1, ww, 1, c);
        rect(x, y, 1, hh, c);
        rect(x + ww - 1, y, 1, hh, c);
        if (hot) {
          hoverId = n;
          text(names[n], x, Math.max(1, y - 10), white);
        }
        if (!cfg.lock[n]) rect(x + ww - 5, y + hh - 5, 5, 5, c);
        if (hit && drag < 0 && hot && !cfg.lock[n]) {
          checkpoint();
          drag = n;
          resize = a >= x + ww - 7 && b >= y + hh - 7;
          dx = a - x;
          dy = b - y;
          grabX = x;
          grabY = y;
        }
      }
      if (editing && drag == n) {
        if (resize) {
          scale = Math.max(.5f, Math.min(2f, (a - grabX) / (float) len));
          this.scale[n] = Math.round(100 * scale);
          aw = Math.max(0, w - Math.round(len * scale));
          ah = Math.max(0, h - Math.round(high * scale));
          x = clamp(grabX, aw);
          y = clamp(grabY, ah);
        } else {
          int grid = gridOn ? 8 : snap[n] == 0 ? 1 : snap[n] * 4;
          x = clamp(Math.round((a - dx) / (float) grid) * grid, aw);
          y = clamp(Math.round((b - dy) / (float) grid) * grid, ah);
          if (magnet) {
            if (Math.abs(x - aw / 2) < 5) x = aw / 2;
            if (Math.abs(y - ah / 2) < 5) y = ah / 2;
            if (x < 4) x = 0;
            if (aw - x < 4) x = aw;
            if (y < 4) y = 0;
            if (ah - y < 4) y = ah;
            for (int k = 0; k < 112; k++)
              if (k != n && opts[k] > 0 && bw[k] > 0) {
                if (Math.abs(x - bx[k]) < 3) x = bx[k];
                if (Math.abs(y - by[k]) < 3) y = by[k];
                if (Math.abs(y - by[k] - bh[k] - 3) < 3) y = by[k] + bh[k] + 3;
              }
          }
          x = clamp(x, aw);
          y = clamp(y, ah);
        }
        px[n] = (int) Math.round(10000.0 * x / Math.max(1, aw));
        py[n] = (int) Math.round(10000.0 * y / Math.max(1, ah));
      }
      if (motion[n] == 1)
        col = mix(col, white, (float) (.24 + .24 * Math.sin(System.nanoTime() * 3e-9 + n)));
      if (editing) {
        bx[n] = x;
        by[n] = y;
        bw[n] = ww;
        bh[n] = hh;
      }
      push(x, y, scale);
      x = y = 0;
      try {

        int opacity = this.opacity[n] * 255 / 100;
        if (keys) {
          inputs(n, col, ((editing ? Math.max(100, opacity) : opacity) << 24) | 0x101626);
          continue;
        }
        int mode = cfg.mode[n];
        if (mode == 1 || mode == 2) opacity = 0;
        if (mode == 3) {
          opacity /= 2;
          card(x, y, len, high, 0x33ffffff);
        }
        if (opacity > 0 || editing)
          card(
              x,
              y,
              len,
              high,
              drag == n
                  ? 0xee325468
                  : ((editing ? Math.max(100, opacity) : opacity) << 24) | 0x181a1f);
        if (mode == 0) rect(x, y + 2, 2, high - 4, col);
        if (pointer) arrow(len - 10, 7, (n == 60 ? 0 : mx) - X, (n == 60 ? 0 : mz) - Z, col);
        if (n == 83) {
          tracker();
          continue;
        }
        if (n == 20) {
          int line = 0;
          for (int i = 0; i < 5; i++)
            if (gear[i] != null) {
              int yy = 4 + line++ * 17,
                  tint =
                      percent[i] <= cfg.warning ? 0xffff5366 : percent[i] <= 30 ? 0xffffb052 : col;
              text(gear[i], 6, yy, white);
              text(percent[i] + "%", len - 32, yy, tint);
              rect(6, yy + 10, len - 12, 2, 0xff394657);
              rect(6, yy + 10, Math.max(1, (len - 12) * percent[i] / 100), 2, tint);
            }
          if (line == 0) text("Brak zużycia", 6, 6, muted);
        } else if (n == 64) {
          for (int i = -67; i <= 67; i++) {
            int deg = Math.floorMod(Math.round(yaw) + i, 360);
            if (deg % 15 == 0) {
              rect(75 + i, 2, 1, deg % 45 == 0 ? 6 : 3, white);
              if (deg % 45 == 0) middle(direction(deg), 75 + i, 10, white);
            }
          }
          rect(74, 0, 3, 7, col);
        } else if (n == 42) {
          for (int j = 0; j < 48; j++) {
            int t = Math.max(1, history[j] * 24 / Math.max(1, best));
            rect(x + 3 + j * 2, y + 26 - t, 1, t, col);
          }
        } else if (mode == 2) plain(s, x + 5, y + 4, white);
        else
          text(
              s,
              x + 5,
              y + 4,
              n == 9
                  ? (ping < 80 ? 0xff4ade80 : ping < 150 ? 0xffffbf54 : 0xffff5555)
                  : mode == 4
                      ? col
                      : (n >= 37 && n <= 40) || n == 61 || n == 62 || n == 70
                          ? 0xffffa35b
                          : label[n] == 1 ? col : white);
      } finally {
        pop();
      }
    }
  }

  int lens = 3, smooth = 120, zoomKey;
  static final String[] binds = {"C", "V", "Z", "F7"};
  boolean focusing;
  long lastLens;
  double amount;

  void adjustLens(double delta) {
    lens = Math.max(2, Math.min(8, lens + (int) Math.signum(delta)));
  }

  int aimColor() {
    return color(49);
  }

  float magnify(float f, long now) {
    boolean on = focusing && opts[73] > 0;
    double step = smooth == 0 ? 1 : Math.min(1, Math.max(0, now - lastLens) / (smooth * 1e6));
    lastLens = now;
    amount = on ? Math.min(1, amount + step) : Math.max(0, amount - step);
    if (amount == 0 || f <= 0 || f >= 179) return f;
    double z = 1 + (lens - 1) * amount * amount * (3 - 2 * amount);
    return (float) Math.toDegrees(2 * Math.atan(Math.tan(Math.toRadians(f) * .5) / z));
  }

  static final int[] baseAim = {0, 5, 1, 2, 1}, maxAim = {4, 12, 5, 8, 1};
  int[] aim = baseAim.clone();

  interface Pixel {
    void draw(int x, int y, int w, int h, int c);
  }

  void reticle(int x, int y) {
    reticle(x, y, this::rect);
  }

  void reticle(int x, int y, Pixel pix) {
    int a = aim[0],
        l = Math.max(1, aim[1]),
        t = Math.max(1, aim[2]),
        gap = a == 2 ? 0 : aim[3],
        u = x - t / 2,
        v = y - t / 2;
    for (int k = aim[4]; k >= 0; k--) {
      int c = (k == 1 ? 0x050608 : aimColor() & 0xffffff) | (opacity[49] * 255 / 100 << 24);
      if (a == 1) {
        int r = (l - 1) / 2;
        pix.draw(u - k - r, v - k - r, t + 2 * k + 2 * r, t + 2 * k + 2 * r, c);
        continue;
      }
      if (a == 3) {
        int r = gap + l;
        pix.draw(u - r - k, v - r - k, 2 * r + t + 2 * k, t + 2 * k, c);
        pix.draw(u - r - k, v + r - k, 2 * r + t + 2 * k, t + 2 * k, c);
        pix.draw(u - r - k, v - r - k, t + 2 * k, 2 * r + t + 2 * k, c);
        pix.draw(u + r - k, v - r - k, t + 2 * k, 2 * r + t + 2 * k, c);
        continue;
      }
      pix.draw(u - gap - l - k, v - k, l + 2 * k, t + 2 * k, c);
      pix.draw(u + t + gap - k, v - k, l + 2 * k, t + 2 * k, c);
      if (a != 4) pix.draw(u - k, v - gap - l - k, t + 2 * k, l + 2 * k, c);
      pix.draw(u - k, v + t + gap - k, t + 2 * k, l + 2 * k, c);
      if (gap == 0) pix.draw(u - k, v - k, t + 2 * k, t + 2 * k, c);
    }
  }

  boolean inventory() {
    for (int i = 97; i <= 100; i++) if (opts[i] > 0) return true;
    for (int i = 74; i < 80; i++) if (opts[i] > 0) return true;
    return false;
  }

  void items(int[] q) {
    String[] labels = {"W plecaku ", "Totemy ", "Mikstury ", "Perły ", "Złote jabłka ", "Strzały "};
    for (int i = 0; i < 6; i++) values[74 + i] = labels[i] + q[i];
  }

  int orbit = 32, ceiling = 320;
  boolean splash;
  long turning, activity = System.nanoTime(), hurt;
  float lost;

  float pan() {
    return turning == 0 ? 0 : (float) (((System.nanoTime() - turning) * 1e-9 * orbit) % 360);
  }

  int page, section, mouseModel, glint, lamp, swing, strength = 65;
  long attacked;
  boolean wasDown;
  static final String[] shapes = {"Klasyczna", "Pionowa", "Przyciski"};
  static final String[] slots = {"Dłoń", "Hełm", "Klata", "Nogi", "Buty"};
  final String[] gear = new String[5];
  final int[] percent = new int[5];

  void equipment(int i, String title, int left, int max) {
    if (max <= 0) {
      gear[i] = null;
      percent[i] = 101;
      return;
    }
    percent[i] = clamp((int) Math.round(100.0 * left / max), 100);
    while (title.length() > 1 && width(title) > 106) title = title.substring(0, title.length() - 1);
    gear[i] = title.equalsIgnoreCase(slots[i]) ? title : slots[i] + "  " + title;
  }

  float shift(int axis) {
    float f = Math.max(0, Math.min(1, (System.nanoTime() - attacked) / (swingTime * 1000000f)));
    float d = (float) Math.sin(Math.PI * f) * strength * .0025f;
    if (swing == 1) return axis == 0 ? -d : axis == 1 ? d * .6f : 0;
    if (swing == 2) return axis == 2 ? -d * 1.6f : axis == 1 ? d * .45f : 0;
    if (swing == 3) return axis == 0 ? d * (2 * f - 1) * 2 : axis == 1 ? -d : 0;
    return 0;
  }

  int bright(int v) {
    return opts[52] == 0 || lamp == 0
        ? v
        : lamp == 1
            ? 15728880
            : 15728640 + 16 * (int) (10 + 5 * Math.sin(System.nanoTime() * 4e-9));
  }

  void middle(String s, int x, int y, int c) {
    text(s, x - width(s) / 2, y, c);
  }

  void keycap(int x, int y, int w, int h, String s, boolean pressed, int c, int base) {
    card(x, y, w, h, pressed ? c : base);
    middle(s, x + w / 2, y + (h - 8) / 2, pressed ? 0xff071322 : white);
  }

  void inputs(int n, int col, int base) {
    if (n == 3) {
      for (int k = 0; k < 4; k++)
        keycap(
            k == 0 ? 22 : (k - 1) * 22,
            k == 0 ? 0 : 22,
            20,
            20,
            "WASD".substring(k, k + 1),
            key(4 + k),
            col,
            base);
      return;
    }
    if (n == 48) {
      keycap(0, 0, 64, 15, "Spacja", key(8), col, base);
      return;
    }
    if (mouseModel == 2) {
      keycap(0, 0, 31, 20, "LPM", mouse(0), col, base);
      keycap(33, 0, 31, 20, "PPM", mouse(1), col, base);
      return;
    }
    int h = mouseModel == 0 ? 49 : 67;
    card(3, 5, 58, h - 12, base);
    card(7, h - 8, 50, 6, base);
    rect(14, h - 2, 36, 2, base);
    keycap(3, 0, 28, 21, "LPM", mouse(0), col, base);
    keycap(33, 0, 28, 21, "PPM", mouse(1), col, base);
    card(30, 6, 4, 10, col);
    middle("CZ", 32, h - 18, col);
    if (mouseModel == 1) {
      card(0, 23, 4, 10, col);
      card(0, 35, 4, 10, col);
    }
  }
}
