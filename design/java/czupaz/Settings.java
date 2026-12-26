package czupaz;

import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

final class Settings {
  static final String[] profiles = {"Main", "PvP", "Survival", "SMP", "BedWars"};
  int profile, warning = 10, accent = 0xff8b5cf6, speed = 100;
  boolean blur = true, notice = true;
  int[] tint = new int[112], mode = new int[112], bind = {344, 342, 295, 74, 72, 67};
  boolean[] fav = new boolean[112], lock = new boolean[112];
  String list = "", error = "";

  String[] tracked() {
    return list.isBlank() ? new String[0] : list.split(",");
  }

  void load(Properties p) {
    profile = Panel.read(p, "profile", 0, 4, 0);
    warning = Panel.read(p, "warning", 1, 75, 10);
    speed = Panel.read(p, "speed", 0, 200, 100);
    blur = !"0".equals(p.getProperty("blur"));
    notice = !"0".equals(p.getProperty("notice"));
    accent = Panel.read(p, "accent", Integer.MIN_VALUE, -1, 0xff8b5cf6);
    int[] def = {
      344, 342, 295, 74, 72, new int[] {67, 86, 90, 296}[Panel.read(p, "bind0", 0, 3, 0)]
    };
    for (int k = 0; k < 6; k++) bind[k] = Panel.read(p, "key" + k, 32, 348, def[k]);
    for (int k = 1; k < 6; k++)
      if (bind[k] == 344) {
        int old = bind[0];
        if (old == 344 || java.util.Arrays.stream(bind, 1, 6).anyMatch(v -> v == old)) {
          for (int candidate : def)
            if (candidate != 344
                && java.util.Arrays.stream(bind, 1, 6).noneMatch(v -> v == candidate)) {
              bind[k] = candidate;
              break;
            }
        } else bind[k] = old;
      }
    bind[0] = 344;
    for (int i = 0; i < 112; i++) {
      fav[i] = "1".equals(p.getProperty("fav" + i));
      lock[i] = "1".equals(p.getProperty("lock" + i));
      mode[i] = Panel.read(p, "mode" + i, 0, 4, 0);
      tint[i] = Panel.read(p, "tint" + i, Integer.MIN_VALUE, 0, 0);
    }
    list = p.getProperty("tracker", "");
    if (!list.matches("[a-zA-Z0-9_]{1,16}(,[a-zA-Z0-9_]{1,16}){0,9}")) list = "";
  }

  void write(Properties p) {
    p.setProperty("profile", "" + profile);
    p.setProperty("accent", "" + accent);
    p.setProperty("speed", "" + speed);
    p.setProperty("warning", "" + warning);
    p.setProperty("blur", blur ? "1" : "0");
    p.setProperty("notice", notice ? "1" : "0");
    p.setProperty("tracker", list);
    for (int i = 0; i < 6; i++) p.setProperty("key" + i, "" + bind[i]);
    for (int i = 0; i < 112; i++) {
      if (fav[i]) p.setProperty("fav" + i, "1");
      if (lock[i]) p.setProperty("lock" + i, "1");
      if (mode[i] != 0) p.setProperty("mode" + i, "" + mode[i]);
      if (tint[i] != 0) p.setProperty("tint" + i, "" + tint[i]);
    }
  }

  Path path(int i) {
    return Path.of("config", "czupaz", profiles[i] + ".json");
  }

  static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

  void store(Panel p) {
    try {
      var q = p.snapshot();
      Path dest = path(profile);
      Files.createDirectories(dest.getParent());
      Path t = Files.createTempFile(dest.getParent(), "save", ".tmp");
      Files.writeString(t, gson.toJson(q));
      Files.move(t, dest, StandardCopyOption.REPLACE_EXISTING);
      Path tmp = Files.createTempFile(Path.of("."), "czupaz", ".tmp");
      try (var w = Files.newBufferedWriter(tmp)) {
        q.store(w, "CzupaZ");
      }
      Files.move(tmp, p.file.toPath(), StandardCopyOption.REPLACE_EXISTING);
      error = "";
    } catch (Exception e) {
      error = "Błąd zapisu ustawień";
    }
  }

  void activate(Panel p, int i) {
    if (profile == i) return;
    store(p);
    if (!error.isEmpty()) return;
    try {
      var q = Files.exists(path(i)) ? parse(Files.readString(path(i))) : p.snapshot();
      q.setProperty("profile", "" + i);
      restore(p, q);
    } catch (Exception e) {
      error = "Błąd odczytu profilu";
    }
  }

  Properties parse(String json) {
    if (json.length() > 64000) throw new IllegalArgumentException();
    var q = gson.fromJson(json, Properties.class);
    if (!q.containsKey("item0")) throw new IllegalArgumentException();
    for (String k : q.stringPropertyNames())
      if (!k.equals("tracker") && !q.getProperty(k).matches("-?[0-9]{1,10}"))
        throw new IllegalArgumentException();
    return q;
  }

  void restore(Panel p, Properties q) {
    var before = p.snapshot();
    try {
      p.apply(q);
      p.undo.clear();
      p.redo.clear();
      p.save();
    } catch (Exception e) {
      p.apply(before);
      error = "Niepoprawny profil";
    }
  }
}
