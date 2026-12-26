package czupaz;

public class Preview extends Panel {
  boolean[] keys = new boolean[12];
  boolean down, opened;

  boolean key(int i) {
    return keys[i];
  }

  boolean mouse(int i) {
    return down && i == 0;
  }

  void rect(int a, int b, int c, int d, int f) {}

  void text(String s, int a, int b, int c) {}

  void sample() {}

  void screen(boolean b) {
    opened = b;
  }

  int width(String s) {
    return s.length() * 6;
  }

  static void click(Desk d, int x, int y) {
    d.x = x;
    d.y = y;
    d.action = 1;
    d.frame();
    d.frame();
  }

  public static void main(String[] args) throws Exception {
    Presence peers = new Presence();
    var id = java.util.UUID.randomUUID();
    peers.accept("bad");
    peers.accept("?" + id);
    assert !peers.contains(id);
    peers.accept("+" + id);
    peers.accept("+" + id);
    assert peers.contains(id);
    peers.accept("-" + id);
    assert !peers.contains(id);
    peers.accept("+" + id);
    peers.clear();
    assert !peers.contains(id);
    var legacy = new java.util.Properties();
    legacy.setProperty("key0", "340");
    legacy.setProperty("key2", "344");
    var settings = new Settings();
    settings.load(legacy);
    assert settings.bind[0] == 344 && settings.bind[2] == 340;
    Preview p = new Preview();
    p.keys[0] = true;
    p.draw(480, 270);
    assert p.opened;
    p.keys[0] = false;
    p.name = "CzupaZ";
    p.opts[3] = p.opts[67] = p.opts[20] = p.opts[49] = 1;
    p.cfg.fav[73] = true;
    Desk d = new Desk(p, true);
    assert d.filtered().size() == 110;
    assert p.lightBoost(.2f) == .2f && p.lowerFire(0f) == 0f;
    p.opts[93] = p.opts[94] = 1;
    assert p.lightBoost(.2f) == 1f && p.lowerFire(0f) < -.1f;
    assert p.flatLight();
    p.opacity[93] = 99;
    assert !p.flatLight();
    p.opacity[93] = 100;
    p.opts[93] = p.opts[94] = 0;
    d.change(7);
    for (int i = 102; i < 112; i++) assert d.filtered().contains(i);
    d.change(0);
    assert Desk.desc.length == 112;
    d.frame();
    var pic = new java.awt.image.BufferedImage(1680, 945, 1);
    var g = pic.createGraphics();
    g.drawImage(Desk.logo, 0, 0, null);
    g.drawImage(
        javax.imageio.ImageIO.read(Desk.class.getResource("/assets/czupazhud/textures/winter.png")),
        0,
        0,
        1680,
        945,
        null);
    g.setColor(new java.awt.Color(0, 0, 0, 123));
    g.fillRect(0, 0, 1680, 945);
    g.drawImage(d.canvas, 204, 126, null);
    g.dispose();
    javax.imageio.ImageIO.write(pic, "png", new java.io.File("menu.png"));
    click(d, 420, 228);
    assert p.opts[93] == 1;
    click(d, 450, 127);
    assert p.cfg.fav[93];
    click(d, 470, 40);
    d.type("zoom");
    assert d.filtered().size() == 1;
    d.change(0);
    click(d, 275, 208);
    assert d.sel == 93;
    d.exit();
    d.frame();
    assert d.sel == -1;
    p.checkpoint();
    p.px[2] = 222;
    p.history(true);
    assert p.px[2] == -1;
    p.history(false);
    assert p.px[2] == 222;
    for (int i = 0; i < 20; i++) p.adjustLens(1);
    assert p.lens == 8;
    for (int i = 0; i < 20; i++) p.adjustLens(-1);
    assert p.lens == 2;
    p.lens = 3;
    p.smooth = 0;
    p.focusing = true;
    assert p.magnify(90, 1) < 45;
    p.focusing = false;
    assert p.magnify(90, 2) == 90;
    p.cfg.list = "Alex,Sam";
    p.cfg.lock[2] = true;
    p.scale[52] = 5;
    p.angles[1] = -125;
    p.view[0] = -75;
    p.stretch[0] = 221;
    p.offScale = 12;
    p.independent = true;
    p.swingTime = 500;
    p.save();
    Preview q = new Preview();
    assert q.scale[52] == 5
        && q.angles[1] == -125
        && q.view[0] == -75
        && q.stretch[0] == 221
        && q.offScale == 12
        && q.independent
        && q.swingTime == 500;
    d.open(52);
    for (int v = 0; v < 3; v++) {
      d.vmTab = v;
      d.frame();
    }
    d.sel = -1;
    assert q.cfg.lock[2] && q.cfg.list.equals("Alex,Sam");
    p.cfg.activate(p, 1);
    p.cfg.list = "Test";
    p.cfg.activate(p, 0);
    assert p.cfg.list.equals("Alex,Sam");
    assert p.cfg
        .parse(Settings.gson.toJson(p.snapshot()))
        .getProperty("tracker")
        .equals("Alex,Sam");
    for (boolean wide : new boolean[] {true, false}) {
      d = new Desk(p, wide);
      for (int i = 0; i < 10; i++) {
        d.change(i);
        d.frame();
      }
      d.change(0);
      for (int n : d.filtered()) {
        d.open(n);
        d.drawer = 1;
        d.frame();
        p.opts[n] = 1;
      }
      p.update(true);
      p.widgets(480, 270, true, 5, 5, false);
    }
    assert Math.abs(Panel.bearing(0, 10, 0)) < 1e-6;
    assert Math.abs(Panel.bearing(10, 0, 0) + Math.PI / 2) < 1e-6;
    assert Math.abs(Panel.bearing(-10, 0, 90)) < 1e-6;
    d = new Desk(p, true);
    assert d.density(3840, 2160);
    d.frame();
    assert d.canvas.getWidth() > 3000;
    assert !d.density(3840, 2160);
    d.x = d.W - 305;
    d.y = 40;
    d.action = 1;
    d.frame();
    assert d.openPacks;
    System.out.println(d.canvas.getWidth() + "x" + d.canvas.getHeight());
    System.out.println(
        "OK 110 cards, 2 layouts, 10 pages, keys, search, fav, options, zoom, HUD, history,"
            + " profiles");
  }
}
