package czupaz;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.function.*;
import javax.imageio.ImageIO;

class Desk {
  static final int H = 692,
      white = 0xffffffff,
      muted = 0xffa0a5b1,
      base = 0xff101114,
      panel = 0xff181a1f,
      tile = 0xff202329,
      hot = 0xff292d35,
      green = 0xff4ade80;
  static final String[] cats = {
    "Wszystkie",
    "Ulubione",
    "Włączone",
    "HUD",
    "PvP",
    "Wygląd",
    "Rozgrywka",
    "Wydajność",
    "Profile",
    "Ustawienia"
  };
  static final String[] themes = {
    "Midnight", "Purple", "Ocean", "Crimson", "Emerald", "Monochrome"
  };
  static final int[] colors = {
    0xff6578da, 0xff8b5cf6, 0xff159ce9, 0xffe44568, 0xff16aa78, 0xffacb2be
  };
  static final String[] desc =
      ("Klatki na sekundę|Kliknięcia lewym przyciskiem|Pozycja w świecie|Ruch na klawiaturze|Czas"
           + " lokalny|Od uruchomienia gry|||Kliknięcia prawym przyciskiem|Opóźnienie"
           + " połączenia|Osoby na liście serwera|Nazwa gracza|Aktualne i maksymalne HP|Punkty"
           + " ochrony|Poziom głodu|Zapas nasycenia|Czas pod wodą|Poziom doświadczenia|Do kolejnego"
           + " poziomu|Nazwa rzeczy w dłoni|Stan zbroi i narzędzia|Rozmiar stosu|Numer pola na"
           + " pasku|Strony świata|Kąt w poziomie|Kąt w pionie|Bloki na sekundę|Tempo"
           + " wznoszenia|Przebyta droga|X i Z podzielone przez 8|Numer obszaru 16 × 16|Godzina w"
           + " grze|Liczba dni świata|Deszcz lub pogoda|Stan sprintu|Stan kucania|Kontakt z"
           + " wodą|Ostrzeżenie o ogniu|Ostrzeżenie przy 3 sercach|Ostrzeżenie o głodzie|Najniższy"
           + " stan sprzętu|Pamięć zajęta przez Javę|Historia płynności gry|Najwyższy wynik"
           + " sesji|Średnia od startu|Start i pauza pomiaru|Suma lewych kliknięć|Przyciski"
           + " myszy|Stan spacji|Własny punkt celowania|Swobodny obrót kamery|Zapisz pozycję i"
           + " dystans|Pozycja, połysk i ruch dłoni|Średni czas z FPS|Procent limitu"
           + " sterty|Naciśnięcia spacji|Rekord lewego CPS|Prędkość w km/h|Czas do zmiany"
           + " pory|Lokalne X i Z|Odległość od 0, 0|Ostrzeżenie od 150 ms|Ostrzeżenie poniżej 45"
           + " FPS|Obrót wokół postaci|Ruchoma skala kierunków|Czas bez ruchu|Pozostałe bloki w"
           + " pionie|Oba przyciski na sekundę|Yaw oraz pitch|Zdrowie, pancerz i ping|Ostatnie"
           + " obrażenia|Do następnego chunka|Kierunek do punktu|Płynne przybliżenie kamery|Suma"
           + " przedmiotu w dłoni|Zapas w ekwipunku|Liczba butelek|Perły Endu w plecaku|Zwykłe i"
           + " zaklęte|Zapas amunicji|Adres aktualnego serwera|Od oczu do celu|Pierwszy efekt i"
           + " czas|Do 10 nicków z listy TAB|Naładowanie uderzenia|Stan tarczy w drugiej ręce|Nazwa"
           + " bloku pod celownikiem|Jasność przy graczu|Prędkość podczas lotu|Podpis klienta i"
           + " FPS|Miejsce w ekwipunku|Postęp dla rzeczy w ręce|Czas i zgony w sesji|Rozjaśnia"
           + " ciemne miejsca|Obniża płomienie na ekranie|Zawartość skrzynki w ekwipunku|Kompaktowe"
           + " statystyki pod F3|Zapas fajerwerków do lotu|Liczba bloków bez shulkerów|Produkty"
           + " spożywcze w plecaku|Liczba skrzynek shulker|Nazwa bieżącego wymiaru|Pomija warstwę"
           + " chmur|Ukrywa deszcz i śnieg|Pomija cienie pod bytami|Wyłącza cieniowanie"
           + " narożników|Ogranicza liczbę efektów|Ukrywa odległe dropy|Pomija odległe"
           + " efekty|Wyłącza rozmycie menu|Pomija niebo i gwiazdy|Wyłącza ciemne brzegi obrazu")
          .split("\\|");
  static final int[] first = {
    93, 94, 95, 96, 102, 103, 104, 105, 106, 107, 108, 109, 110, 111, 60, 51, 97, 98, 99, 100, 101,
    0, 67, 3, 49, 73, 52, 20, 83, 9, 47, 63, 64, 84, 86, 87, 89, 82, 40
  };
  static final String[] aliases = {"fps", "cps", "coordinates", "keystrokes", "clock", "playtime"};

  static String title(int i) {
    return Panel.names[i].replaceAll(" \\((Alt|J|F6|H)\\)$", "");
  }

  static String alias(int i) {
    return i < 6
        ? aliases[i]
        : switch (i) {
          case 20 -> "armor status durability";
          case 49 -> "crosshair";
          case 67 -> "cps";
          case 47 -> "mouse";
          case 84 -> "attack indicator";
          case 86 -> "waila block indicator";
          case 51 -> "waypoints";
          case 95 -> "shulker box preview";
          case 97 -> "rockets";
          case 101 -> "dimension";
          case 82 -> "potion effects";
          case 89 -> "watermark";
          default -> "";
        };
  }

  static int group(int i) {
    return switch (i) {
      case 102, 103, 104, 105, 106, 107, 108, 109, 110, 111, 96, 0, 41, 42, 43, 44, 53, 54, 62 -> 7;
      case 95, 49, 50, 52, 63, 73, 89, 93, 94 -> 5;
      case 1,
          8,
          9,
          12,
          13,
          20,
          38,
          40,
          47,
          56,
          67,
          69,
          70,
          75,
          76,
          77,
          78,
          79,
          81,
          82,
          84,
          85,
          91 ->
          4;
      case 2,
          23,
          26,
          29,
          30,
          31,
          32,
          33,
          45,
          51,
          58,
          59,
          60,
          65,
          66,
          71,
          72,
          80,
          83,
          86,
          87,
          88,
          90,
          92 ->
          6;
      default -> 3;
    };
  }

  static final int[] special = {-1, 50, 63, 45, 51, 73};

  static int keyId(int i) {
    for (int k = 0; k < 6; k++) if (special[k] == i) return k;
    return -1;
  }

  static String key(int k) {
    return k >= 290 && k <= 314
        ? "F" + (k - 289)
        : switch (k) {
          case 344 -> "R Shift";
          case 342 -> "L Alt";
          case 340 -> "L Shift";
          case 32 -> "Spacja";
          default -> k >= 33 && k < 127 ? "" + (char) k : "Key " + k;
        };
  }

  static Font normal, bold;
  static BufferedImage logo;

  static {
    try {
      normal =
          Font.createFont(
              0, Desk.class.getResourceAsStream("/assets/czupazhud/Inter_400Regular.ttf"));
      bold =
          Font.createFont(0, Desk.class.getResourceAsStream("/assets/czupazhud/Inter_700Bold.ttf"));
      logo = ImageIO.read(Desk.class.getResourceAsStream("/assets/czupazhud/textures/mono.png"));
    } catch (Exception e) {
      normal = new Font("SansSerif", 0, 14);
      bold = normal.deriveFont(Font.BOLD);
    }
  }

  final Panel p;
  final Settings cfg;
  final int W, cols;
  BufferedImage canvas;
  boolean openPacks;
  double density = 1;

  boolean density(int width, int height) {
    double next = Math.max(1, Math.min(3, Math.min(width * .79 / W, height * .8 / H)));
    int w = (int) Math.ceil(W * next), h = (int) Math.ceil(H * next);
    if (w == canvas.getWidth() && h == canvas.getHeight()) return false;
    canvas = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    density = next;
    dirty = true;
    return true;
  }

  Graphics2D g;
  int x, y, cat, sel = -1, focus, listen = -1, slider = -1, action, accent, order;
  boolean dirty = true, down, close, edit, blocking;
  double scroll, target, dt, drawer;
  long last, opened = System.nanoTime(), until, closing;
  String query = "", field = "", msg = "", clipboard = "", export = null;
  double[] hover = new double[112], on = new double[112];

  Desk(Panel panel, boolean wide) {
    p = panel;
    cfg = p.cfg;
    cols = wide ? 4 : 3;
    W = wide ? 1272 : 1060;
    canvas = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
    for (int i = 0; i < 112; i++) on[i] = p.opts[i];
  }

  void tell(String s) {
    msg = s;
    until = System.nanoTime() + 2300000000L;
    dirty = true;
  }

  boolean hit(int a, int b, int w, int h) {
    return !blocking && x >= a && x < a + w && y >= b && y < b + h;
  }

  boolean take(int a, int b, int w, int h) {
    if (action == 1 && hit(a, b, w, h)) {
      action = 0;
      dirty = true;
      return true;
    }
    return false;
  }

  void color(int c) {
    g.setColor(new Color(c, true));
  }

  void box(int a, int b, int w, int h, int r, int c) {
    color(c);
    g.fillRoundRect(a, b, w, h, r * 2, r * 2);
  }

  void rim(int a, int b, int w, int h, int r, int c) {
    color(c);
    g.setStroke(new BasicStroke(1));
    g.drawRoundRect(a, b, w - 1, h - 1, 2 * r, 2 * r);
  }

  void txt(String s, int a, int b, int size, int c, boolean heavy) {
    g.setFont((heavy ? bold : normal).deriveFont((float) size));
    color(c);
    g.drawString(s, a, b);
  }

  void fit(String s, int a, int b, int w, int size, int c, boolean heavy) {
    g.setFont((heavy ? bold : normal).deriveFont((float) size));
    FontMetrics fm = g.getFontMetrics();
    if (fm.stringWidth(s) > w) {
      while (!s.isEmpty() && fm.stringWidth(s + "…") > w) s = s.substring(0, s.length() - 1);
      s += "…";
    }
    color(c);
    g.drawString(s, a, b);
  }

  boolean button(String s, int a, int b, int w, int h, boolean active) {
    box(a, b, w, h, 8, active ? accent : hit(a, b, w, h) ? hot : tile);
    rim(a, b, w, h, 8, 0x15ffffff);
    g.setFont(bold.deriveFont(13f));
    txt(s, a + (w - g.getFontMetrics().stringWidth(s)) / 2, b + h / 2 + 5, 13, white, true);
    return take(a, b, w, h);
  }

  void icon(int kind, int a, int b, int c, double size) {
    var old = g.getTransform();
    g.translate(a, b);
    g.scale(size, size);
    color(c);
    g.setStroke(new BasicStroke(1.8f, 1, 1));
    switch (kind) {
      case 18:
        g.drawRoundRect(-10, -8, 20, 17, 3, 3);
        g.drawLine(-10, -1, 10, -1);
        g.fillRoundRect(-2, -3, 4, 6, 2, 2);
        break;
      case 19:
        g.drawPolygon(new int[] {0, 9, 0, -9}, new int[] {-10, 9, 5, 9}, 4);
        break;
      case 20:
        g.rotate(.7);
        g.drawPolygon(
            new int[] {0, 4, 4, 7, 7, -7, -7, -4, -4},
            new int[] {-12, -6, 0, 3, 6, 6, 3, 0, -6},
            9);
        g.drawOval(-1, -5, 2, 2);
        g.drawLine(0, 8, 0, 12);
        break;
      case 21:
        g.drawPolygon(new int[] {0, 10, 10, 0, -10, -10}, new int[] {-11, -5, 5, 11, 5, -5}, 6);
        g.drawLine(-10, -5, 0, 1);
        g.drawLine(0, 1, 10, -5);
        g.drawLine(0, 1, 0, 11);
        break;
      case 22:
        g.drawRoundRect(-9, -5, 18, 15, 12, 12);
        g.drawLine(0, -3, 0, -8);
        g.drawLine(0, -8, 5, -11);
        break;
      case 23:
        g.drawOval(-10, -10, 20, 20);
        g.drawOval(-4, -10, 8, 20);
        g.drawLine(-10, 0, 10, 0);
        break;
      case 25:
        g.drawPolygon(
            new int[] {0, -8, -6, 1, 1, 5, 8, 6}, new int[] {10, 4, -3, -11, -2, -5, 4, 8}, 8);
        break;
      case 0:
        for (int j = 0; j < 4; j++) g.drawRoundRect(-9 + j % 2 * 11, -9 + j / 2 * 11, 7, 7, 2, 2);
        break;
      case 1:
        var star = new Path2D.Float();
        for (int i = 0; i < 10; i++) {
          double t = i * .628319, r = i % 2 == 0 ? 10 : 4.7;
          if (i == 0) star.moveTo(0, -10);
          else star.lineTo(r * Math.sin(t), -r * Math.cos(t));
        }
        star.closePath();
        if (c == 0xffffc461) g.fill(star);
        else g.draw(star);
        break;
      case 2:
        g.drawRoundRect(-10, -6, 20, 12, 12, 12);
        g.fillOval(0, -4, 8, 8);
        break;
      case 3:
        g.drawRoundRect(-10, -8, 20, 15, 3, 3);
        g.drawLine(-4, 10, 4, 10);
        g.drawLine(0, 7, 0, 10);
        break;
      case 4:
        g.drawPolygon(new int[] {-9, 0, 9, 7, 0, -7}, new int[] {-7, -10, -7, 4, 10, 4}, 6);
        g.drawLine(0, -5, 0, 4);
        break;
      case 5:
        g.drawOval(-11, -7, 22, 14);
        g.drawOval(-4, -4, 8, 8);
        break;
      case 6:
        g.drawOval(-10, -10, 20, 20);
        g.drawPolygon(new int[] {-6, -1, 6, 1}, new int[] {6, -1, -6, 1}, 4);
        break;
      case 7:
        g.drawArc(-10, -8, 20, 20, -28, 236);
        g.drawLine(0, 2, 6, -5);
        g.fillOval(-2, 0, 4, 4);
        break;
      case 8:
        g.drawOval(-4, -10, 8, 8);
        g.drawArc(-9, 1, 18, 16, 0, 180);
        break;
      case 9:
        g.drawOval(-7, -7, 14, 14);
        g.drawOval(-2, -2, 4, 4);
        for (int i = 0; i < 8; i++) {
          g.drawLine(0, -7, 0, -10);
          g.rotate(Math.PI / 4);
        }
        break;
      case 10:
        g.drawOval(-9, -9, 14, 14);
        g.drawLine(3, 3, 9, 9);
        break;
      case 11:
        g.drawLine(-6, -6, 6, 6);
        g.drawLine(-6, 6, 6, -6);
        break;
      case 12:
        g.drawOval(-8, -8, 16, 16);
        for (int i = 0; i < 4; i++) {
          g.drawLine(0, -11, 0, -5);
          g.rotate(Math.PI / 2);
        }
        break;
      case 13:
        g.drawRoundRect(-7, -10, 14, 20, 12, 12);
        g.drawLine(0, -6, 0, -2);
        break;
      case 14:
        g.drawRoundRect(-11, -7, 22, 14, 3, 3);
        for (int i = -7; i <= 7; i += 5) g.drawLine(i, -2, i, -1);
        g.drawLine(-5, 3, 5, 3);
        break;
      case 15:
        for (int i = 0; i < 4; i++) g.fillRoundRect(-10 + i * 6, 4 - i * 5, 4, 5 + i * 5, 2, 2);
        break;
      case 16:
        g.drawLine(-8, 8, 9, -9);
        g.drawLine(-9, 1, -1, 9);
        g.drawLine(3, -9, 9, -9);
        g.drawLine(9, -9, 9, -3);
        break;
      case 17:
        g.drawOval(-9, -9, 18, 18);
        g.drawLine(0, -5, 0, 0);
        g.drawLine(0, 0, 5, 3);
        break;
      default:
        for (int j = 0; j < 3; j++) {
          g.drawLine(-9, j * 6 - 6, 9, j * 6 - 6);
          g.fillOval(j == 1 ? 2 : -6, j * 6 - 8, 5, 5);
        }
    }
    g.setTransform(old);
  }

  int symbol(int n) {
    return switch (n) {
      case 102, 103, 110 -> 23;
      case 104, 105, 111 -> 9;
      case 106, 108 -> 12;
      case 107 -> 21;
      case 109 -> 10;
      case 93 -> 9;
      case 94 -> 25;
      case 95, 100 -> 18;
      case 96 -> 3;
      case 60 -> 12;
      case 51 -> 19;
      case 97 -> 20;
      case 98 -> 21;
      case 99 -> 22;
      case 101 -> 23;
      case 0, 26, 57 -> 7;
      case 1, 8, 47, 67 -> 13;
      case 3, 48 -> 14;
      case 49, 81 -> 12;
      case 73 -> 10;
      case 52, 84 -> 16;
      case 9, 61 -> 15;
      case 83, 11, 10 -> 8;
      case 4, 5, 45, 65, 92 -> 17;
      default -> group(n);
    };
  }

  double step(double v, double target, int ms) {
    double r = cfg.speed == 0 ? 1 : dt * cfg.speed / 100 / ms;
    if (Math.abs(v - target) <= r) return target;
    dirty = true;
    return v + Math.copySign(r, target - v);
  }

  void toggle(int n) {
    p.opts[n] ^= 1;
    p.save();
    if (cfg.notice) tell(title(n) + (p.opts[n] > 0 ? "  •  Włączono" : "  •  Wyłączono"));
    dirty = true;
  }

  void sw(int n, int a, int b) {
    on[n] = step(on[n], p.opts[n], 150);
    box(a, b, 37, 21, 11, p.mix(0xff525866, green, (float) on[n]));
    box(a + 3 + (int) (16 * on[n]), b + 3, 15, 15, 8, white);
    if (take(a - 6, b - 5, 49, 31)) toggle(n);
  }

  void open(int n) {
    slider = -1;
    sel = n;
    drawer = 0;
    listen = -1;
    focus = 0;
    field = "";
    dirty = true;
  }

  void resetScroll() {
    target = scroll = 0;
    dirty = true;
  }

  void change(int i) {
    slider = -1;
    cat = i;
    query = "";
    focus = 0;
    listen = -1;
    resetScroll();
  }

  boolean match(int n) {
    return Panel.module(n)
        && (cat == 0 || cat == 1 && cfg.fav[n] || cat == 2 && p.opts[n] > 0 || group(n) == cat)
        && (query.isBlank()
            || (title(n) + " " + alias(n) + " " + desc[n])
                .toLowerCase(Locale.ROOT)
                .contains(query.toLowerCase(Locale.ROOT)));
  }

  ArrayList<Integer> filtered() {
    var out = new ArrayList<Integer>();
    for (int n : first) if (match(n)) out.add(n);
    for (int i = 0; i < 112; i++) if (match(i) && !out.contains(i)) out.add(i);
    return out;
  }

  void card(int n, int a, int b, int w) {
    boolean over = hit(a, b, w, 152) && y >= 99 && y < H - 14;
    hover[n] = step(hover[n], over ? 1 : 0, 120);
    float t = (float) hover[n];
    int light = p.mix(accent, white, .28f);
    box(a, b, w, 152, 12, p.mix(tile, hot, t));
    rim(
        a,
        b,
        w,
        152,
        12,
        over ? light : p.opts[n] > 0 ? (accent & 0xffffff) | 0x8a000000 : 0x15ffffff);
    box(a + 15, b + 14, 38, 38, 10, (accent & 0xffffff) | 0x24000000);
    icon(symbol(n), a + 34, b + 33, light, 1.08 + t * .1);
    if (n >= 102) {
      box(a + 64, b + 19, 50, 24, 7, 0x2435d99e);
      txt("FPS", a + 77, b + 36, 12, 0xff69efbd, true);
    }
    if (p.opts[n] != 0) box(a + 15, b + 108, w - 30, 2, 1, (accent & 0xffffff) | 0x66000000);
    icon(1, a + w - 26, b + 27, cfg.fav[n] ? 0xffffc461 : muted, .91);
    int bind = keyId(n);
    if (bind > 0) txt(key(cfg.bind[bind]), a + 65, b + 37, 12, muted, true);
    fit(title(n), a + 15, b + 77, w - 24, 17, white, true);
    fit(desc[n], a + 15, b + 98, w - 26, 13, muted, false);
    sw(n, a + w - 53, b + 116);
    icon(9, a + 26, b + 126, muted, .82);
    txt("Opcje", a + 43, b + 131, 12, muted, true);
    if (take(a + w - 46, b + 6, 41, 40)) {
      cfg.fav[n] = !cfg.fav[n];
      p.save();
    }
    if (over && (take(a, b, w, 152) || action == 2)) {
      action = 0;
      open(n);
    }
  }

  void sidebar() {
    box(0, 0, 211, H, 16, panel);
    box(194, 0, 17, H, 0, panel);
    if (logo != null) g.drawImage(logo, 22, 23, 35, 35, null);
    txt("CzupaZ", 69, 45, 21, white, true);
    txt("1.0.0", 151, 44, 12, accent, true);
    int total = 0;
    for (int z = 0; z < p.opts.length; z++) if (Panel.module(z) && p.opts[z] > 0) total++;
    box(16, H - 119, 178, 28, 8, tile);
    txt("Aktywne   " + total + " / 110", 30, H - 100, 13, accent, true);
    for (int i = 0; i < 10; i++) {
      int b = 91 + i * 46 + (i >= 3 ? 13 : 0) + (i >= 8 ? 13 : 0);
      boolean active = cat == i;
      if (active || hit(12, b, 187, 40))
        box(12, b, 187, 40, 8, active ? (accent & 0xffffff) | 0x32000000 : tile);
      if (active) box(12, b + 9, 3, 22, 2, accent);
      icon(i, 36, b + 20, active ? p.mix(accent, white, .36f) : muted, .83);
      txt(cats[i], 59, b + 25, 14, active ? white : muted, active);
      if (take(12, b, 187, 40)) change(i);
    }
    box(16, H - 81, 178, 1, 0, 0x18ffffff);
    if (logo != null) g.drawImage(logo, 23, H - 57, 34, 34, null);
    fit(p.name.isBlank() ? "CzupaZ" : p.name, 68, H - 43, 133, 14, white, true);
    txt("Fabric   /   1.21.11", 68, H - 24, 12, muted, false);
  }

  void bar() {
    txt(cats[cat], 236, 49, 22, white, true);
    box(424, 22, W - 798, 40, 10, tile);
    rim(424, 22, W - 798, 40, 10, focus == 1 ? accent : 0x14ffffff);
    icon(10, 446, 42, muted, .78);
    fit(
        query.isBlank() && focus != 1 ? "Szukaj modułu…" : query + (focus == 1 ? "|" : ""),
        466,
        47,
        W - 851,
        14,
        query.isEmpty() ? muted : white,
        false);
    if (take(424, 22, W - 798, 40)) {
      cat = 0;
      focus = 1;
      resetScroll();
    }
    if (button("Paczki", W - 353, 22, 90, 40, false)) openPacks = true;
    if (button("Edytuj HUD", W - 255, 22, 125, 40, true)) {
      if (p.inGame()) edit = true;
      else tell("Wejdź do świata, aby edytować HUD");
    }
    for (int i = 0; i < 2; i++) {
      int a = W - 116 + i * 48;
      box(a, 22, 40, 40, 9, hit(a, 22, 40, 40) ? hot : tile);
      icon(9 + 2 * i, a + 20, 42, white, .85);
      if (take(a, 22, 40, 40)) {
        if (i == 1) exit();
        else change(9);
      }
    }
    box(211, 82, W - 211, 1, 0, 0x15ffffff);
    box(236, 65, 41, 3, 1, accent);
  }

  void grid() {
    var list = filtered();
    int rows = (list.size() + cols - 1) / cols, max = Math.max(0, rows * 166 - 572);
    target = Math.max(0, Math.min(max, target));
    scroll =
        cfg.speed == 0
            ? target
            : scroll + (target - scroll) * (1 - Math.exp(-dt * .018 * cfg.speed / 100));
    if (Math.abs(target - scroll) > .4) dirty = true;
    else scroll = target;
    if (list.isEmpty()) txt("Brak modułów w tym widoku", 242, 160, 17, muted, false);
    int cw = (W - 245) / cols;
    Shape old = g.getClip();
    g.clipRect(220, 99, W - 230, H - 113);
    boolean prev = blocking;
    blocking |= y < 99 || y > H - 14;
    for (int k = 0; k < list.size(); k++) {
      int b = 101 + (k / cols) * 166 - (int) scroll;
      if (b < -53 || b > H - 14) continue;
      card(list.get(k), 234 + k % cols * cw, b, cw - 14);
    }
    blocking = prev;
    g.setClip(old);
    if (max > 0) {
      int h = Math.max(29, 560 * 560 / (560 + max));
      box(W - 12, 102 + (int) ((560 - h) * Math.min(1, scroll / max)), 4, h, 2, 0xff525866);
    }
  }

  int A, B;
  boolean importNow, changed;

  void exit() {
    dirty = true;
    if (listen >= 0) listen = -1;
    else if (focus != 0) focus = 0;
    else if (sel >= 0) sel = -1;
    else if (edit) {
      edit = false;
      p.drag = -1;
      p.save();
    } else if (closing == 0) closing = System.nanoTime();
  }

  void type(String s) {
    if (listen >= 0) return;
    dirty = true;
    if (focus == 1 && query.length() < 45) {
      query += s;
      resetScroll();
    }
    if (focus == 2 && s.matches("[a-fA-F0-9]") && field.length() < 6) {
      field += s;
      if (field.length() == 6) setColor(0xff000000 | Integer.parseInt(field, 16));
    }
    if (focus == 3 && s.matches("[a-zA-Z0-9_,]") && field.length() < 169) field += s;
  }

  void input(int k) {
    dirty = true;
    if (k == 256) {
      exit();
      return;
    }
    if (listen >= 0) {
      if (k < 32 || k > 348 || k == 257 || k == 259) return;
      for (int i = 0; i < 6; i++)
        if (i != listen && cfg.bind[i] == k) {
          tell("Ten klawisz jest zajęty");
          return;
        }
      cfg.bind[listen] = k;
      listen = -1;
      p.save();
      return;
    }
    if (k == 259) {
      if (focus == 1 && !query.isEmpty()) {
        query = query.substring(0, query.length() - 1);
        resetScroll();
      } else if (!field.isEmpty()) field = field.substring(0, field.length() - 1);
    }
    if (k == 257) {
      if (focus == 3) names();
      else focus = 0;
    }
    if (k == cfg.bind[0] && focus == 0) exit();
  }

  void names() {
    if (field.isEmpty() || field.matches("[a-zA-Z0-9_]{1,16}(,[a-zA-Z0-9_]{1,16}){0,9}")) {
      cfg.list = field;
      focus = 0;
      p.save();
      tell("Zapisano listę");
    } else tell("Podaj do 10 nicków po przecinku");
  }

  void line(String s, int val, int min, int max, IntConsumer f) {
    txt(s, A, B + 14, 13, muted, true);
    txt("" + val, A + 303, B + 14, 14, white, true);
    int len = (val - min) * 342 / (max - min);
    box(A, B + 26, 342, 5, 3, hot);
    box(A, B + 26, len, 5, 3, accent);
    box(A + len - 6, B + 22, 13, 13, 7, white);
    if (take(A - 6, B + 17, 355, 23)) slider = B;
    if (slider == B) {
      f.accept(min + (int) Math.round(Math.max(0, Math.min(1, (x - A) / 342.)) * (max - min)));
      changed = dirty = true;
    }
    B += 46;
  }

  void setColor(int c) {
    if (sel < 0) cfg.accent = c;
    else cfg.tint[sel] = c;
    dirty = changed = true;
  }

  void picker() {
    int c = sel < 0 ? cfg.accent : p.color(sel);
    box(A, B, 38, 33, 8, c);
    if (button(
        focus == 2 ? "#" + field + "|" : String.format("#%06X", c & 0xffffff),
        A + 45,
        B,
        100,
        33,
        false)) {
      focus = 2;
      field = "";
    }
    txt(
        "RGB   " + (c >> 16 & 255) + "   " + (c >> 8 & 255) + "   " + (c & 255),
        A + 158,
        B + 21,
        13,
        white,
        false);
    B += 41;
    for (int i = 0; i < 171; i++) {
      color(Color.HSBtoRGB(i / 171f, .76f, 1));
      g.fillRect(A + i * 2, B, 2, 26);
    }
    if (take(A, B, 342, 26)) slider = B;
    if (slider == B) setColor(Color.HSBtoRGB((x - A) / 342f, .76f, 1));
    B += 37;
  }

  void bind(int i) {
    if (button(
        (i == 0 ? "Menu" : "Skrót")
            + "    ·    "
            + (listen == i ? "Naciśnij klawisz" : key(cfg.bind[i])),
        A,
        B,
        342,
        32,
        listen == i)) {
      focus = 0;
      listen = i;
    }
    B += 41;
  }

  void page() {
    A = 246;
    B = 152;
    if (cat == 8) {
      txt("Profil gry", A, 128, 17, white, true);
      for (int i = 0; i < 5; i++) {
        if (button(Settings.profiles[i], A, B, 342, 46, i == cfg.profile)) cfg.activate(p, i);
        B += 55;
      }
      txt("Dane JSON", A, B + 28, 16, white, true);
      B += 46;
      if (button("Kopiuj profil", A, B, 164, 40, false))
        export = Settings.gson.toJson(p.snapshot());
      if (button("Wklej profil", A + 176, B, 166, 40, false)) importNow = true;
      txt("Import zastąpi ustawienia aktywnego profilu.", A, B + 70, 13, muted, false);
    } else {
      txt("Motyw", A, 128, 17, white, true);
      for (int i = 0; i < 6; i++) {
        int a = A + i % 2 * 180, b = B + i / 2 * 47;
        if (button(themes[i], a, b, 168, 38, cfg.accent == colors[i])) setColor(colors[i]);
        box(a + 9, b + 14, 10, 10, 5, colors[i]);
      }
      B += 150;
      picker();
      line("Szybkość animacji (%)", cfg.speed, 0, 200, v -> cfg.speed = v);
      if (button("Rozmycie", A, B, 162, 36, cfg.blur)) {
        cfg.blur = !cfg.blur;
        changed = true;
      }
      if (button("Powiadomienia", A + 174, B, 168, 36, cfg.notice)) {
        cfg.notice = !cfg.notice;
        changed = true;
      }
      B += 54;
      box(A, B, 342, 42, 9, tile);
      txt("Menu modułów", A + 14, B + 27, 15, white, true);
      txt("Prawy Shift", A + 222, B + 27, 15, accent, true);
      A += 390;
      B = 153;
      txt("Kolor własny", A, 128, 17, white, true);
      for (int i = 0; i < 3; i++) {
        int bit = 16 - i * 8;
        line(
            new String[] {"R", "G", "B"}[i],
            cfg.accent >> bit & 255,
            0,
            255,
            v -> setColor(cfg.accent & ~(255 << bit) | v << bit));
      }
      box(A, B + 16, 342, 120, 14, cfg.accent);
    }
  }

  void reset(int n) {
    cfg.lock[n] = false;
    cfg.mode[n] = cfg.tint[n] = 0;
    p.scale[n] = 100;
    p.opacity[n] = 78;
    p.px[n] = p.py[n] = -1;
    switch (n) {
      case 93 -> p.opacity[93] = 100;
      case 94 -> p.opacity[94] = 65;
      case 49 -> p.aim = Panel.baseAim.clone();
      case 52 -> {
        Arrays.fill(p.view, 50);
        Arrays.fill(p.angles, 0);
        Arrays.fill(p.stretch, 100);
        Arrays.fill(p.off, 0);
        p.swingTime = 310;
        p.independent = false;
        p.offScale = 100;
        p.swing = p.lamp = p.glint = 0;
        p.strength = 50;
      }
      case 73 -> {
        p.lens = 4;
        p.smooth = 120;
      }
      case 50 -> p.sense = 100;
      case 63 -> p.orbit = 30;
      case 47 -> p.mouseModel = 0;
      case 66 -> p.ceiling = 320;
      case 40 -> cfg.warning = 10;
      case 83 -> cfg.list = "";
    }
    p.save();
  }

  int vmTab;

  void side() {
    int n = sel;
    drawer = step(drawer, 1, 250);
    int a = W - (int) (398 * (1 - Math.pow(1 - drawer, 3)));
    box(0, 0, W, H, 16, 0x99050910);
    box(a, 0, 400, H, 16, panel);
    A = a + 28;
    B = 117;
    if (action == 1 && x < a) {
      action = 0;
      focus = 0;
      listen = -1;
      sel = -1;
      dirty = true;
      return;
    }
    icon(symbol(n), A + 13, 42, accent, 1);
    fit(title(n), A + 38, 49, 248, 20, white, true);
    sw(n, A + 307, 30);
    fit(desc[n], A, 81, 340, 14, muted, false);
    if (keyId(n) > 0) bind(keyId(n));
    if (n >= 102) {
      String[] hints = {
        "Usuwa tylko chmury. Nie zmienia pogody.",
        "Nie zmienia pogody na serwerze.",
        "Obejmuje graczy, moby i przedmioty.",
        "Po zamknięciu menu odświeża teren.",
        "Może ukryć część efektów walki.",
        "Dotyczy przedmiotów na ziemi.",
        "Ogranicza tworzenie nowych cząstek.",
        "Dotyczy rozmycia interfejsu gry.",
        "Ukrywa także słońce i księżyc.",
        "Pomija nakładkę na brzegach ekranu."
      };
      box(A, B, 342, 98, 12, tile);
      txt("WYDAJNOŚĆ", A + 14, B + 29, 13, accent, true);
      fit(hints[n - 102], A + 14, B + 58, 312, 14, white, false);
      txt("Zmiana lokalna", A + 14, B + 81, 12, muted, false);
      B += 120;
      if (n >= 106 && n <= 108) {
        line(n == 106 ? "Redukcja" : "Zasięg", p.opacity[n], 0, 100, v -> p.opacity[n] = v);
        txt(
            n == 106
                ? "1 na " + (2 + p.opacity[n] * 6 / 100) + " efektów"
                : "Do " + (8 + p.opacity[n] * 56 / 100) + " bloków",
            A,
            B + 20,
            15,
            white,
            true);
      }
    } else if (n == 95 || n == 96) {
      line("Krycie panelu (%)", p.opacity[n], 20, 100, v -> p.opacity[n] = v);
      picker();
      txt(
          n == 95 ? "Najedź na shulkera. Shift pokazuje opis." : "Naciśnij F3 podczas gry.",
          A,
          B + 18,
          14,
          muted,
          false);
    } else if (n == 93 || n == 94) {
      line(
          n == 93 ? "Rozjaśnienie (%)" : "Obniżenie ognia (%)",
          p.opacity[n],
          0,
          100,
          v -> p.opacity[n] = v);
      txt(
          n == 93 ? "100% wyłącza też cienie i półmrok." : "Ogień nadal zadaje obrażenia.",
          A,
          B + 18,
          14,
          muted,
          false);
    } else if (n == 73) {
      line("Przybliżenie ×", p.lens, 2, 8, v -> p.lens = v);
      line("Płynność (ms)", p.smooth, 0, 300, v -> p.smooth = v);
      txt("Przytrzymaj skrót i przewiń rolkę myszy.", A, B + 20, 14, muted, false);
    } else if (n == 50) line("Czułość (%)", p.sense, 25, 200, v -> p.sense = v);
    else if (n == 63) line("Obrót (°/s)", p.orbit, 5, 160, v -> p.orbit = v);
    else if (n == 52) {
      for (int i = 0; i < 3; i++)
        if (button(
            new String[] {"Pozycja", "Obrót", "Druga ręka"}[i],
            A + i * 116,
            B,
            110,
            34,
            i == vmTab)) {
          vmTab = i;
          slider = -1;
        }
      B += 43;
      if (vmTab == 1) {
        for (int j = 0; j < 3; j++) {
          int k = j;
          line("Obrót " + "XYZ".charAt(j) + " (°)", p.angles[j], -180, 180, v -> p.angles[k] = v);
        }
        for (int j = 0; j < 3; j++) {
          int k = j;
          line("Skala " + "XYZ".charAt(j) + " (%)", p.stretch[j], 10, 250, v -> p.stretch[k] = v);
        }
        line("Czas własnego ruchu (ms)", p.swingTime, 60, 900, v -> p.swingTime = v);
      } else if (vmTab == 2) {
        if (button(
            p.independent ? "Osobna pozycja i skala" : "Użyj osobnych ustawień",
            A,
            B,
            342,
            36,
            p.independent)) {
          p.independent = !p.independent;
          p.save();
        }
        B += 54;
        if (p.independent) {
          for (int j = 0; j < 3; j++) {
            int k = j;
            line("Przesunięcie " + "XYZ".charAt(j), p.off[j], -125, 125, v -> p.off[k] = v);
          }
          line("Skala drugiej ręki (%)", p.offScale, 5, 250, v -> p.offScale = v);
        }
      } else {
        for (int i = 0; i < 3; i++) {
          int j = i;
          line(
              "Przesunięcie " + "XYZ".charAt(j),
              p.view[j] - 50,
              -125,
              125,
              v -> p.view[j] = v + 50);
        }
        line("Skala (%)", p.scale[n], 5, 250, v -> p.scale[n] = v);
        line("Siła ruchu", p.strength, 0, 100, v -> p.strength = v);
        line(
            "Swing   ·   " + new String[] {"Standard", "Skos", "Pchnięcie", "Łuk"}[p.swing],
            p.swing,
            0,
            3,
            v -> p.swing = v);
        line(
            "Połysk   ·   " + new String[] {"Standard", "Zawsze", "Nigdy"}[p.glint],
            p.glint,
            0,
            2,
            v -> p.glint = v);
        line(
            "Światło   ·   " + new String[] {"Standard", "Jasne", "Puls"}[p.lamp],
            p.lamp,
            0,
            2,
            v -> p.lamp = v);
      }
    } else if (n == 49) {
      for (int i = 0; i < 5; i++) {
        int j = i;
        line(
            new String[] {"Kształt", "Długość", "Grubość", "Odstęp", "Obrys"}[i],
            p.aim[i],
            i == 1 || i == 2 ? 1 : 0,
            Panel.maxAim[i],
            v -> p.aim[j] = v);
      }
      picker();
      line("Krycie (%)", p.opacity[49], 1, 100, v -> p.opacity[49] = v);
      box(A, B, 342, 118, 12, 0xff44515e);
      p.reticle(
          0,
          0,
          (x, y, w, h, c) -> {
            color(c);
            g.fillRect(A + 171 + 2 * x, B + 58 + 2 * y, 2 * w, 2 * h);
          });
    } else {
      if (n == 83) {
        txt("Nicki po przecinku   ·   Enter zapisuje", A, B + 13, 13, muted, false);
        B += 20;
        box(A, B, 342, 36, 8, tile);
        String t = focus == 3 ? field + "|" : cfg.list;
        txt(
            t.isEmpty() ? "Dodaj graczy…" : t.substring(Math.max(0, t.length() - 33)),
            A + 9,
            B + 23,
            14,
            white,
            false);
        if (take(A, B, 342, 36)) {
          focus = 3;
          field = cfg.list;
        }
        B += 48;
      }
      if (n == 47)
        line("Mysz   ·   " + Panel.shapes[p.mouseModel], p.mouseModel, 0, 2, v -> p.mouseModel = v);
      if (n == 40) line("Ostrzegaj poniżej (%)", cfg.warning, 1, 75, v -> cfg.warning = v);
      if (n == 66) line("Limit wysokości", p.ceiling, 1, 512, v -> p.ceiling = v);
      line("Skala (%)", p.scale[n], 50, 200, v -> p.scale[n] = v);
      if (button(
          "Styl   ·   "
              + new String[] {"Accent", "Classic", "Minimal", "Glass", "Modern"}[cfg.mode[n]],
          A,
          B,
          342,
          35,
          false)) cfg.mode[n] = (cfg.mode[n] + 1) % 5;
      B += 47;
      if (cfg.mode[n] != 1 && cfg.mode[n] != 2)
        line("Krycie tła (%)", p.opacity[n], 0, 100, v -> p.opacity[n] = v);
      picker();
      if (button(
          cfg.lock[n] ? "Pozycja zablokowana" : "Zablokuj pozycję", A, B, 342, 35, cfg.lock[n]))
        cfg.lock[n] = !cfg.lock[n];
    }
    if (button("Reset", A, 628, 118, 39, false)) reset(n);
    if (button("Gotowe", A + 129, 628, 213, 39, true)) {
      if (focus == 3) names();
      if (focus != 3) {
        focus = 0;
        listen = -1;
        sel = -1;
        p.save();
      }
    }
  }

  void frame() {
    long now = System.nanoTime();
    dt = last == 0 ? 16 : (now - last) * 1e-6;
    last = now;
    dirty = false;
    accent = cfg.accent;
    if (action == 1 && focus == 1) focus = 0;
    if (!down && slider >= 0) slider = -1;
    g = canvas.createGraphics();
    g.scale(density, density);
    g.setRenderingHint(
        RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    g.setComposite(AlphaComposite.Clear);
    g.fillRect(0, 0, W, H);
    g.setComposite(AlphaComposite.SrcOver);
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(
        RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    g.setClip(new RoundRectangle2D.Double(0, 0, W, H, 34, 34));
    box(0, 0, W, H, 16, base);
    blocking = sel >= 0;
    sidebar();
    bar();
    if (cat < 8) grid();
    else page();
    blocking = false;
    if (sel >= 0) side();
    if (!down) {
      slider = -1;
      if (changed) {
        p.save();
        changed = false;
      }
    }
    if (!cfg.error.isEmpty()) {
      tell(cfg.error);
      cfg.error = "";
    }
    if (now < until) {
      box(W - 358, H - 77, 341, 59, 11, hot);
      fit(msg, W - 344, H - 43, 315, 14, white, true);
      box(W - 350, H - 22, (int) (322 * (until - now) / 2300000000.), 3, 2, accent);
      dirty = true;
    }
    rim(0, 0, W, H, 16, 0x27ffffff);
    g.dispose();
    action = 0;
  }
}
