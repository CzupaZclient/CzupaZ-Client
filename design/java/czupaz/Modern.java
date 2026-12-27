package czupaz;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.*;
import org.lwjgl.glfw.GLFW;

public class Modern extends Panel implements ClientModInitializer, HudRenderCallback {
  class_310 mc;
  class_332 ui;
  long window;
  int[] codes = {344, 265, 264, 257, 87, 65, 83, 68, 32, 74, 72, 82};
  public static Modern self;

  public boolean shulker(class_332 c, class_1799 stack, int x, int y) {
    if (class_310.method_1551().field_1724 == null
        || opts[95] == 0
        || stack.method_7960()
        || !(stack.method_7909() instanceof class_1747 block)
        || !(block.method_7711() instanceof class_2480)) return false;
    var client = class_310.method_1551();
    long win = client.method_22683().method_4490();
    if (GLFW.glfwGetKey(win, 340) == 1
        || GLFW.glfwGetKey(win, 344) == 1
        || !client.field_1724.field_7512.method_34255().method_7960()) return false;
    var items = class_2371.method_10213(27, class_1799.field_8037);
    var contents = stack.method_58694(class_9334.field_49622);
    if (contents == null) return false;
    contents.method_57492(items);
    int
        a =
            Math.max(
                2, Math.min(c.method_51421() - 176, x + 180 < c.method_51421() ? x + 9 : x - 182)),
        b = Math.max(2, Math.min(c.method_51443() - 82, y - 34));
    c.method_71048();
    c.method_25294(a, b, a + 174, b + 79, (Math.max(51, opacity[95] * 255 / 100) << 24) | 0x14151d);
    c.method_25294(a, b, a + 174, b + 2, color(95));
    String title = stack.method_7964().getString();
    while (client.field_1772.method_1727(title) > 158 && title.length() > 1)
      title = title.substring(0, title.length() - 1);
    c.method_25303(client.field_1772, title, a + 6, b + 6, white);
    for (int i = 0; i < 27; i++) {
      int u = a + 7 + 18 * (i % 9), v = b + 20 + 18 * (i / 9);
      var it = items.get(i);
      c.method_25294(u - 1, v - 1, u + 16, v + 16, 0x443d4260);
      if (!it.method_7960()) {
        c.method_51427(it, u, v);
        c.method_51431(client.field_1772, it, u, v);
      }
    }
    return true;
  }

  public boolean debugPanel(class_332 c) {
    var client = class_310.method_1551();
    var p = client.field_1724;
    if (opts[96] == 0 || p == null || !client.method_53526().method_53536()) return false;
    var rt = Runtime.getRuntime();
    var net = client.method_1562();
    var row = net == null ? null : net.method_2871(p.method_5667());
    var lines = new java.util.ArrayList<String>();
    lines.add("CzupaZ   /   1.21.11");
    lines.add(
        client.method_47599() + " FPS   •   " + (row == null ? "—" : row.method_2959() + " ms"));
    lines.add(
        "RAM  "
            + ((rt.totalMemory() - rt.freeMemory()) >> 20)
            + " / "
            + (rt.maxMemory() >> 20)
            + " MB");
    if (!client.method_1555()) {
      int x = (int) Math.floor(p.method_23317()), z = (int) Math.floor(p.method_23321());
      if(!Frost.streamer)lines.add("XYZ   " + x + "  " + (int) Math.floor(p.method_23318()) + "  " + z);
      if(!Frost.streamer)lines.add("Chunk   " + (x >> 4) + "   " + (z >> 4));
      lines.add(
          "Kierunek   "
              + new String[] {"S", "SW", "W", "NW", "N", "NE", "E", "SE"}
                  [Math.floorMod(Math.round(p.method_36454() / 45), 8)]);
      lines.add(
          "Światło   "
              + client.field_1687.method_22339(
                  new class_2338(x, (int) Math.floor(p.method_23318()), z)));
    }
    int x = c.method_51421() - 151;
    c.method_25294(
        x,
        6,
        x + 145,
        18 + lines.size() * 12,
        (Math.max(51, opacity[96] * 255 / 100) << 24) | 0x14151d);
    c.method_25294(x, 6, x + 2, 18 + lines.size() * 12, color(96));
    int y = 13;
    for (String line : lines) {
      c.method_25303(client.field_1772, line, x + 8, y, y == 13 ? color(96) : white);
      y += 12;
    }
    return true;
  }

  public static boolean free;
  public static float angle, tilt;

  public static float rotation() {
    return angle + (self == null ? 0 : self.pan());
  }

  class_5498 old;

  public static float hurtStrength=1, walkStrength=1;
  static float strength(String value){
    return Math.max(0,Math.min(100,Integer.parseInt(value)))/100f;
  }
  public void onInitializeClient() {
    try {
      var camera=java.nio.file.Files.readAllLines(java.nio.file.Path.of("czupaz-camera.txt"));
      if(camera.size()==2){hurtStrength=strength(camera.get(0));walkStrength=strength(camera.get(1));}
    } catch (java.io.IOException | NumberFormatException ignored) {}
    self = this;
    Badges.init();
    HudRenderCallback.EVENT.register(this);
  }

  public static void position(class_4587 stack, class_1268 hand, class_742 player) {
    if (self == null || self.opts[52] == 0) return;
    boolean alt = hand == class_1268.field_5810, custom = alt && self.independent;
    int sign = (player.method_6068() == class_1306.field_6182) ^ alt ? -1 : 1;
    float x = custom ? self.off[0] * .008f + self.shift(0) : self.offset(0);
    float y = custom ? self.off[1] * .008f + self.shift(1) : self.offset(1);
    float depth = custom ? self.off[2] * .008f + self.shift(2) : self.offset(2);
    float z = (custom ? self.offScale : self.scale[52]) * .01f;
    stack.method_46416(x + .52f * sign, y - .48f, depth - .72f);
    if ((self.angles[0] | self.angles[1] | self.angles[2]) != 0) {
      float deg = (float) Math.PI / 180;
      stack.method_22907(
          new org.joml.Quaternionf()
              .rotationXYZ(
                  self.angles[0] * deg, self.angles[1] * deg * sign, self.angles[2] * deg * sign));
    }
    stack.method_22905(
        z * self.stretch[0] * .01f, z * self.stretch[1] * .01f, z * self.stretch[2] * .01f);
    stack.method_46416(-.52f * sign, .48f, .72f);
  }

  boolean lensChanged;

  public boolean wheel(long window, double delta) {
    if (mc == null
        || mc.field_1755 != null
        || !inGame()
        || window != mc.method_22683().method_4490()
        || opts[73] == 0
        || delta == 0
        || GLFW.glfwGetKey(window, cfg.bind[5]) != 1) return false;
    adjustLens(delta);
    lensChanged = true;
    return true;
  }

  @Override
  int aimColor() {
    return mc != null
            && mc.field_1765 instanceof class_3966 hit
            && hit.method_17782() instanceof class_1657
        ? 0xffff5555
        : color(49);
  }

  final java.util.Map<String, class_8685> faces = new java.util.HashMap<>();

  private static volatile int effects;
  private static volatile int distances;

  public static boolean fast(int n) {
    return (effects & (1 << (n - 102))) != 0;
  }

  public static boolean flat() {
    return (effects & 1024) != 0;
  }

  public static int range(int n) {
    return 8 + ((distances >> ((n - 106) * 8)) & 255) * 56 / 100;
  }

  public static int stride() {
    return 2 + (distances & 255) * 6 / 100;
  }

  void syncEffects() {
    int next = flatLight() ? 1024 : 0;
    for (int i = 102; i < 112; i++) if (opts[i] != 0) next |= 1 << (i - 102);
    distances = opacity[106] | (opacity[107] << 8) | (opacity[108] << 16);
    int prev = effects;
    effects = next;
    if (((prev ^ next) & (1024 | 8)) != 0 && mc.field_1687 != null) mc.field_1769.method_3279();
  }

  public void camera() {
    mc = class_310.method_1551();
    if (!(mc.field_1755 instanceof Editor)) syncEffects();
    boolean ready = mc.field_1724 != null && mc.field_1755 == null,
        spin =
            ready
                && opts[63] > 0
                && GLFW.glfwGetKey(mc.method_22683().method_4490(), cfg.bind[2]) == 1;
    focusing =
        ready && opts[73] > 0 && GLFW.glfwGetKey(mc.method_22683().method_4490(), cfg.bind[5]) == 1;
    if (!focusing && lensChanged) {
      lensChanged = false;
      save();
    }
    if (spin && turning == 0) turning = System.nanoTime();
    if (!spin) turning = 0;
    boolean on =
        spin
            || (ready
                && opts[50] > 0
                && GLFW.glfwGetKey(mc.method_22683().method_4490(), cfg.bind[1]) == 1);
    if (on && !free) {
      angle = mc.field_1724.method_36454();
      tilt = mc.field_1724.method_36455();
      old = mc.field_1690.method_31044();
      mc.field_1690.method_31043(class_5498.field_26665);
    }
    if (!on && free) mc.field_1690.method_31043(old);
    free = on;
  }

  public void onHudRender(class_332 ctx, class_9779 ticks) {
    mc = class_310.method_1551();
    if (mc.field_1724 == null || mc.field_1755 != null) {

      return;
    }
    ui = ctx;
    class_1041 win = mc.method_22683();
    window = win.method_4490();
    draw(win.method_4486(), win.method_4502());
    notices(win.method_4486(), win.method_4502());
  }

  boolean key(int n) {
    return GLFW.glfwGetKey(
            window,
            n == 0
                ? GLFW.GLFW_KEY_RIGHT_SHIFT
                : n == 9 ? cfg.bind[3] : n == 10 ? cfg.bind[4] : codes[n])
        == 1;
  }

  boolean mouse(int n) {
    return GLFW.glfwGetMouseButton(window, n) == 1;
  }

  int width(String s) {
    return mc.field_1772.method_1727(s);
  }

  void push(int x, int y, float z) {
    ui.method_51448().pushMatrix();
    ui.method_51448().translate(x, y);
    ui.method_51448().scale(z);
  }

  void pop() {
    ui.method_51448().popMatrix();
  }

  public static int light(int v) {
    return self == null ? v : self.bright(v);
  }

  public static boolean foil(Object stack, boolean v) {
    if (self == null || self.opts[52] == 0 || self.glint == 0 || self.mc == null) return v;
    var p = self.mc.field_1724;
    if (p == null || stack != p.method_6047()) return v;
    return self.glint == 1;
  }

  public static float factor() {
    return self == null ? .15f : self.sensitivity();
  }

  public boolean aim(class_332 ctx) {
    if (opts[49] == 0) return false;
    var prev = ui;
    ui = ctx;
    try {
      reticle(ctx.method_51421() / 2, ctx.method_51443() / 2);
    } finally {
      ui = prev;
    }
    return true;
  }

  public static float lens(float f) {
    return self == null ? f : self.magnify(f, System.nanoTime());
  }

  void sample() {
    class_746 p = mc.field_1724;
    if (p == null || mc.field_1687 == null) return;
    X = p.method_23317();
    Y = p.method_23318();
    Z = p.method_23321();
    yaw = p.method_36454();
    pitch = p.method_36455();
    hp = p.method_6032();
    full = p.method_6063();
    armor = p.method_6096();
    food = p.method_7344().method_7586();
    sat = p.method_7344().method_7589();
    air = p.method_5669();
    level = p.field_7520;
    progress = p.field_7510;
    slot = p.method_31548().method_67532();
    ticks = mc.field_1687.method_8532();
    rain = mc.field_1687.method_8419();
    sprinting = p.method_5624();
    sneak = p.method_5715();
    water = p.method_5799();
    burn = p.method_5809();
    name = mc.method_1548().method_1676();
    class_634 net = mc.method_1562();
    if (net != null) {
      players = net.method_2880().size();
      class_640 info = net.method_2871(p.method_5667());
      ping = info == null ? 0 : info.method_2959();
    }
    int j = 1;
    for (class_1304 k :
        new class_1304[] {
          class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166
        }) {
      var part = p.method_6118(k);
      if (part.method_7963())
        equipment(
            j,
            part.method_7964().getString(),
            part.method_7936() - part.method_7919(),
            part.method_7936());
      else gear[j] = null;
      j++;
    }
    class_1799 stack = p.method_6047();
    hand = stack.method_7960() ? "Pusta ręka" : stack.method_7964().getString();
    count = stack.method_7947();
    maxLife = stack.method_7963() ? stack.method_7936() : 0;
    leftLife = maxLife - stack.method_7919();
    if (inventory()) {
      int[] q = new int[10];
      var inv = p.method_31548();
      for (int i = 0; i < inv.method_5439(); i++) {
        var it = inv.method_5438(i);
        if (it.method_7960()) continue;
        var item = it.method_7909();
        int c = it.method_7947();
        if (item == class_1802.field_8639) q[6] += c;
        if (item instanceof class_1747 block) {
          if (block.method_7711() instanceof class_2480) q[9] += c;
          else q[7] += c;
        }
        if (it.method_58694(class_9334.field_50075) != null) q[8] += c;
        if (item == stack.method_7909()) q[0] += c;
        if (item == class_1802.field_8288) q[1] += c;
        if (item == class_1802.field_8574
            || item == class_1802.field_8436
            || item == class_1802.field_8150) q[2] += c;
        if (item == class_1802.field_8634) q[3] += c;
        if (item == class_1802.field_8463 || item == class_1802.field_8367) q[4] += c;
        if (item == class_1802.field_8107
            || item == class_1802.field_8236
            || item == class_1802.field_8087) q[5] += c;
      }
      items(q);
      values[97] = "Rakiety  " + q[6];
      values[98] = "Bloki  " + q[7];
      values[99] = "Jedzenie  " + q[8];
      values[100] = "Shulkery  " + q[9];
    }
    if (opts[101] > 0)
      values[101] =
          switch (mc.field_1687.method_27983().method_29177().toString()) {
            case "minecraft:overworld" -> "Overworld";
            case "minecraft:the_nether" -> "Nether";
            case "minecraft:the_end" -> "End";
            default -> mc.field_1687.method_27983().method_29177().toString();
          };
    if (opts[80] > 0) values[80] = mc.method_1558() == null ? "Solo" : mc.method_1558().field_3761;
    if (opts[81] > 0)
      values[81] =
          mc.field_1765 == null || mc.field_1765.method_17783() == class_239.class_240.field_1333
              ? null
              : dec(p.method_33571().method_1022(mc.field_1765.method_17784())) + " m";
    if (opts[82] > 0) {
      values[82] = null;
      for (var fx : p.method_6026()) {
        values[82] =
            class_2561.method_43471(fx.method_5586()).getString()
                + " "
                + (fx.method_5578() + 1)
                + "   "
                + (fx.method_5584() < 0 ? "∞" : time(fx.method_5584() / 20))
                + "  ("
                + p.method_6026().size()
                + ")";
        break;
      }
    }
    modules.update(this, p);
  }

  void text(String s, int x, int y, int c) {
    ui.method_25303(mc.field_1772, s, x, y, c);
  }

  void rect(int x, int y, int w, int h, int c) {
    ui.method_25294(x, y, x + w, y + h, c);
  }

  void screen(boolean open) {
    mc.method_1507(open ? new Editor() : null);
  }

  final ModuleManager modules = new ModuleManager();

  record Note(String nick, boolean on, long created) {}

  final java.util.Deque<Note> notes = new java.util.ArrayDeque<>();

  void notifyPlayer(String s, boolean b) {
    if (notes.size() >= 4) notes.removeFirst();
    notes.add(new Note(s, b, System.nanoTime()));
  }

  void notices(int w, int h) {
    long now = System.nanoTime();
    while (!notes.isEmpty() && now - notes.peek().created > 3500000000L) notes.removeFirst();
    int y = h - 41;
    for (Note n : notes) {
      double t = (now - n.created) * 1e-6;
      int x =
          w - 135 + (int) (cfg.speed == 0 ? 0 : 135 * Math.max(0, 1 - Math.min(t, 3500 - t) / 250));
      card(x, y, 128, 29, 0xf0181a1f);
      text(Frost.streamer?"Gracz":n.nick, x + 6, y + 4, white);
      text(n.on ? "Na liście TAB" : "Poza listą TAB", x + 6, y + 15, muted);
      rect(x + 3, y + 27, (int) (122 * (1 - t / 3500)), 2, n.on ? 0xff4ade80 : 0xffff5555);
      y -= 32;
    }
  }

  boolean inGame() {
    return mc.field_1724 != null;
  }

  void plain(String s, int x, int y, int c) {
    ui.method_51433(mc.field_1772, s, x, y, c, false);
  }

  void tracker() {
    var net = mc.method_1562();
    int y = 3;
    if (cfg.list.isEmpty()) text("Dodaj nicki w opcjach", 4, 4, muted);
    for (String nick : cfg.tracked()) {
      var info = net == null ? null : net.method_2874(nick);
      if (info != null) {
        if (faces.size() > 20) faces.clear();
        faces.put(nick, info.method_52810());
      }
      if (faces.containsKey(nick)) class_7532.method_52722(ui, faces.get(nick), 4, y, 12);
      else rect(4, y, 12, 12, 0xff525866);
      text(nick, 20, y + 2, info == null ? 0xffff5555 : 0xff4ade80);
      y += 16;
    }
  }

  public static void settings() {
    if (self == null) return;
    self.mc = class_310.method_1551();
    self.window = self.mc.method_22683().method_4490();
    self.screen(true);
  }

  class Editor extends class_437 {
    final class_437 parent = mc.field_1755;
    final Desk d = new Desk(Modern.this, mc.method_22683().method_4489() >= 1680);
    final class_2960 id = class_2960.method_60655("czupazhud", "desk");
    class_1043 texture;
    int sx, sy, tw, th, click;
    long upload;

    Editor() {
      super(class_2561.method_43470("CzupaZ Client"));
      name = mc.method_1548().method_1676();
      drag = -1;
    }

    @Override
    public boolean method_25421() {
      return parent != null && parent.method_25421();
    }

    @Override
    public void method_25432() {
      save();
      if (texture != null) {
        mc.method_1531().method_4615(id);
        texture = null;
      }
      shift = key(0);
    }

    @Override
    public void method_25419() {
      mc.method_1507(parent);
    }

    @Override
    public void method_25420(class_332 c, int a, int b, float f) {}

    @Override
    public boolean method_25404(class_11908 e) {
      if (d.edit && e.comp_4795() == 256) {
        drag = -1;
        d.edit = false;
        d.dirty = true;
        save();
      } else d.input(e.comp_4795());
      return true;
    }

    @Override
    public boolean method_25400(class_11905 e) {
      d.type(e.method_74226());
      return true;
    }

    @Override
    public boolean method_25401(double x, double y, double u, double v) {
      if (d.sel < 0 && !d.edit) {
        d.target -= v * 85;
        d.dirty = true;
      }
      return true;
    }

    @Override
    public boolean method_25402(class_11909 e, boolean dbl) {
      click = e.method_74245() + 1;
      d.down = click == 1;
      d.dirty = true;
      return true;
    }

    @Override
    public boolean method_25406(class_11909 e) {
      d.down = false;
      d.dirty = true;
      return true;
    }

    void layoutHud(int w, int h, int a, int b) {
      if (!inGame()) {
        d.edit = false;
        return;
      }
      if (gridOn) {
        for (int i = 8; i < w; i += 8) rect(i, 0, 1, h, 0x1dffffff);
        for (int i = 8; i < h; i += 8) rect(0, i, w, 1, 0x1dffffff);
      }
      if (magnet && drag >= 0) {
        rect(w / 2, 0, 1, h, cfg.accent);
        rect(0, h / 2, w, 1, cfg.accent);
      }
      update(true);
      hoverId = -1;
      widgets(w, h, true, a, b, click == 1 && b < h - 24);
      if (click == 2 && hoverId >= 0) {
        d.edit = false;
        d.open(hoverId);
      }
      if (!d.down && drag >= 0) {
        drag = -1;
        save();
      }
      String[] labels = {"Dodaj", "Siatka", "Magnes", "Cofnij", "Ponów", "Reset", "Zapisz"};
      int r = Math.min(w / 7, 62);
      int q = (w - r * 7) / 2;
      for (int i = 0; i < 7; i++, q += r) {
        boolean over = b >= h - 23 && a >= q && a < q + r;
        card(
            q,
            h - 23,
            r - 2,
            19,
            over || i == 1 && gridOn || i == 2 && magnet ? cfg.accent : 0xee181a1f);
        text(labels[i], q + (r - Modern.this.width(labels[i])) / 2, h - 17, white);
        if (over && click == 1)
          switch (i) {
            case 0 -> {
              d.edit = false;
              d.change(0);
            }
            case 1 -> gridOn = !gridOn;
            case 2 -> magnet = !magnet;
            case 3, 4 -> history(i == 3);
            case 5 -> {
              checkpoint();
              for (int k = 0; k < 112; k++)
                if (!cfg.lock[k]) {
                  px[k] = py[k] = -1;
                  scale[k] = 100;
                }
            }
            case 6 -> {
              save();
              d.edit = false;
              d.dirty = true;
            }
          }
      }
    }

    @Override
    public void method_25394(class_332 c, int a, int b, float f) {
      ui = c;
      int w = c.method_51421(), h = c.method_51443();
      if (d.edit && d.closing == 0) {
        layoutHud(w, h, a, b);
        click = 0;
        return;
      }
      long now = System.nanoTime();
      double t =
          cfg.speed == 0
              ? 1
              : Math.min(
                  1,
                  (now - (d.closing == 0 ? d.opened : d.closing))
                      * 1e-6
                      * cfg.speed
                      / (d.closing == 0 ? 22000 : 16000));
      if (d.closing != 0 && t >= 1) {
        method_25419();
        return;
      }
      double z = d.closing == 0 ? 1 - Math.pow(1 - t, 3) : 1 - t * t * t;
      if (cfg.blur && opts[109] == 0) c.method_71278();
      rect(0, 0, w, h, ((int) (111 * z) << 24) | 0x03040a);
      double scale = Math.min(w * .79 / d.W, h * .80 / Desk.H) * (.96 + .04 * z);
      tw = Math.max(1, (int) (scale * d.W));
      th = Math.max(1, (int) (scale * Desk.H));
      sx = (w - tw) / 2;
      sy = (h - th) / 2;
      int mx = Math.floorDiv((a - sx) * d.W, tw), my = Math.floorDiv((b - sy) * Desk.H, th);
      if (d.x != mx || d.y != my) d.dirty = true;
      d.x = mx;
      d.y = my;
      d.action = click;
      click = 0;
      if (d.density(mc.method_22683().method_4489(), mc.method_22683().method_4506())
          && texture != null) {
        mc.method_1531().method_4615(id);
        texture = null;
      }
      if (texture == null) {
        texture = new class_1043("CzupaZ", d.canvas.getWidth(), d.canvas.getHeight(), true);
        mc.method_1531().method_4616(id, texture);
        d.dirty = true;
        upload = 0;
      }
      if (d.dirty && (now - upload > 14500000L || d.action != 0 || !d.down && d.slider >= 0)) {
        d.frame();
        if (d.openPacks) {
          d.openPacks = false;
          mc.method_1507(new Packs(this));
          return;
        }
        upload = now;
        if (d.export != null) {
          mc.field_1774.method_1455(d.export);
          d.export = null;
          d.tell("Skopiowano profil");
        }
        if (d.importNow) {
          d.importNow = false;
          try {
            var q = cfg.parse(mc.field_1774.method_1460());
            q.setProperty("profile", "" + cfg.profile);
            cfg.restore(Modern.this, q);
            d.dirty = true;
          } catch (Exception e) {
            d.tell("Niepoprawny profil JSON");
          }
        }
        var im = texture.method_4525();
        int[] data =
            ((java.awt.image.DataBufferInt) d.canvas.getRaster().getDataBuffer()).getData();
        var dst =
            org.lwjgl.system.MemoryUtil.memIntBuffer(
                ((czupaz.mixin.ImageAccess) (Object) im).czPointer(), data.length);
        for (int i = 0; i < data.length; i++) {
          int v = data[i];
          dst.put(i, (v & 0xff00ff00) | ((v & 255) << 16) | ((v >>> 16) & 255));
        }
        texture.method_4524();
      }
      c.method_25290(class_10799.field_56883, id, sx, sy, 0f, 0f, tw, th, tw, th);
      if (d.sel < 0 && inGame() && mc.method_1562() != null) {
        var info = mc.method_1562().method_2871(mc.field_1724.method_5667());
        if (info != null)
          class_7532.method_52722(
              c,
              info.method_52810(),
              sx + (int) (23 * scale),
              sy + (int) (635 * scale),
              Math.max(1, (int) (34 * scale)));
      }
    }
  }
}
