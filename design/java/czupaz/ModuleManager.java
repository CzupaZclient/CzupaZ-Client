package czupaz;

import java.util.*;
import net.minecraft.*;

final class ModuleManager {
  interface Module {
    String sample(Modern m, class_746 p);
  }

  final Module[] batch = {
    new Tracker(),
    new Attack(),
    new Shield(),
    new Target(),
    new Light(),
    new Flight(),
    new Branding(),
    new Slots(),
    new Cooldown(),
    new Session()
  };

  void update(Modern m, class_746 p) {
    for (int i = 0; i < batch.length; i++) {
      int n = i + 83;
      m.values[n] = m.opts[n] == 0 ? null : batch[i].sample(m, p);
    }
  }

  static class Tracker implements Module {
    final Map<String, Boolean> seen = new HashMap<>();

    public String sample(Modern m, class_746 p) {
      var net = m.mc.method_1562();
      if (net == null) return null;
      var list = m.cfg.tracked();
      seen.keySet().retainAll(Arrays.asList(list));
      for (String nick : list) {
        boolean online = net.method_2874(nick) != null;
        var was = seen.put(nick, online);
        if (was != null && was != online && m.cfg.notice) m.notifyPlayer(nick, online);
      }
      return "";
    }
  }

  static class Attack implements Module {
    public String sample(Modern m, class_746 p) {
      return "Atak  " + Math.round(100 * p.method_7261(0f)) + "%";
    }
  }

  static class Shield implements Module {
    public String sample(Modern m, class_746 p) {
      var s = p.method_6079();
      return s.method_7909() == class_1802.field_8255
          ? (p.method_6039() ? "Blok  " : "Tarcza  ") + (s.method_7936() - s.method_7919())
          : null;
    }
  }

  static class Target implements Module {
    public String sample(Modern m, class_746 p) {
      return m.mc.field_1765 instanceof class_3965 hit
              && hit.method_17783() == class_239.class_240.field_1332
          ? m.mc.field_1687.method_8320(hit.method_17777()).method_26204().method_9518().getString()
          : null;
    }
  }

  static class Light implements Module {
    public String sample(Modern m, class_746 p) {
      return "Światło  "
          + m.mc.field_1687.method_22339(
              new class_2338((int) Math.floor(m.X), (int) Math.floor(m.Y), (int) Math.floor(m.Z)));
    }
  }

  static class Flight implements Module {
    public String sample(Modern m, class_746 p) {
      return p.method_6128()
          ? "Lot  " + Panel.dec(20 * p.method_18798().method_1033()) + " m/s"
          : null;
    }
  }

  static class Branding implements Module {
    public String sample(Modern m, class_746 p) {
      return "CzupaZ   /   " + m.fps + " FPS";
    }
  }

  static class Slots implements Module {
    public String sample(Modern m, class_746 p) {
      int c = 0;
      for (int i = 0; i < 36; i++) if (p.method_31548().method_5438(i).method_7960()) c++;
      return "Wolne  " + c + " / 36";
    }
  }

  static class Cooldown implements Module {
    public String sample(Modern m, class_746 p) {
      var item = p.method_6047();
      float f = item.method_7960() ? 0 : p.method_7357().method_7905(item, 0f);
      return f > 0 ? item.method_7964().getString() + "  " + Math.round((1 - f) * 100) + "%" : null;
    }
  }

  static class Session implements Module {
    int deaths;
    boolean dead;

    public String sample(Modern m, class_746 p) {
      boolean d = p.method_29504();
      if (d && !dead) deaths++;
      dead = d;
      return Panel.time((System.nanoTime() - m.start) / 1000000000L) + "  /  Zgony " + deaths;
    }
  }
}
