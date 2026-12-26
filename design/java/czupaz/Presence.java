package czupaz;

import java.util.*;

final class Presence {
  private final Set<UUID> members = new HashSet<>();

  void accept(String s) {
    if (s.length() != 37) return;
    try {
      UUID id = UUID.fromString(s.substring(1));
      if (s.charAt(0) == '-') members.remove(id);
      else if (s.charAt(0) == '+' && members.size() < 4096) members.add(id);
    } catch (IllegalArgumentException ignored) {
    }
  }

  boolean contains(UUID id) {
    return members.contains(id);
  }

  void clear() {
    members.clear();
  }
}
