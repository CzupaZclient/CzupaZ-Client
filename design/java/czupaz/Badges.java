package czupaz;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.minecraft.*;

public final class Badges {
  static final Presence peers = new Presence();
  static final class_11719.class_11721 FONT =
      new class_11719.class_11721(class_2960.method_60655("czupazhud", "clover"));
  static final class_2960 SKIN = class_2960.method_60655("czupazhud", "local_skin");
  static boolean applied, slim;
  static String owner = "";

  static final Map<UUID,String> outfits=new HashMap<>();
  static final Map<UUID,Silk> cloth=new HashMap<>();
  public static boolean hidden(){return Frost.on("hidePeers");}
  public static String outfit(UUID id){return peers.contains(id)?outfits.get(id):Cloud.look(id);}
  static String sent="";
  static int timer;
  static void clear(){Cloud.clear();peers.clear();outfits.clear();cloth.clear();timer=0;sent="";}
  static void accept(String s){
    if(s.length()==47&&s.charAt(0)=='@'){
      try{
        UUID id=UUID.fromString(s.substring(1,37));String code=CloverRelay.sanitize(s.substring(37));
        if(code!=null&&peers.contains(id))outfits.put(id,"@"+code);
      }catch(IllegalArgumentException ignored){}
    }else{
      peers.accept(s);
      if(s.startsWith("-")){outfits.keySet().removeIf(id->!peers.contains(id));cloth.keySet().removeIf(id->!peers.contains(id));}
    }
  }
  static void share(class_310 mc){
    if(timer-->0)return;timer=20;Cloud.tick(mc);
    if(!ClientPlayNetworking.canSend(CloverRelay.Dress.ID))return;
    String code=CloverRelay.sanitize(Vanity.get(mc.method_1548().method_1676()));
    if(code!=null&&!code.equals(sent)){ClientPlayNetworking.send(new CloverRelay.Dress(code));sent=code;}
  }
  static void init() {
    ClientPlayConnectionEvents.INIT.register((handler, mc) -> clear());
    ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> clear());
    ClientPlayConnectionEvents.JOIN.register((handler, sender, mc) -> readSkin(mc));
    ClientPlayNetworking.registerGlobalReceiver(
        CloverRelay.Badge.ID,
        (packet, ctx) -> {
          accept(packet.signal());
        });
  }

  static void remember(class_310 mc) {
    try {
      String url = "", variant = "WIDE";
      var auth = mc.method_53462();
      for (var prop : auth.properties().get("textures")) {
        if (prop.value().length() > 32768) continue;
        var obj =
            com.google.gson.JsonParser.parseString(
                    new String(
                        Base64.getDecoder().decode(prop.value()),
                        java.nio.charset.StandardCharsets.UTF_8))
                .getAsJsonObject();
        var body = obj.getAsJsonObject("textures").getAsJsonObject("SKIN");
        if (body == null) continue;
        String src = body.get("url").getAsString();
        if (src.matches("https?://textures[.]minecraft[.]net/texture/[a-fA-F0-9]{32,64}"))
          url = src;
        if (body.has("metadata")
            && body.getAsJsonObject("metadata").has("model")
            && "slim".equalsIgnoreCase(body.getAsJsonObject("metadata").get("model").getAsString()))
          variant = "SLIM";
      }
      Path dir = Files.createDirectories(Path.of("config", "czupaz"));
      Files.write(dir.resolve("last-player.txt"), List.of(owner, url, variant));
    } catch (Exception ignored) {
    }
  }

  static void readSkin(class_310 mc) {
    if (applied) mc.method_1531().method_4615(SKIN);
    applied = false;
    owner = mc.method_1548().method_1676();
    if (!owner.matches("[A-Za-z0-9_]{1,16}")) return;
    remember(mc);
    try {
      Path dir = Path.of("config", "czupaz", "skins");
      Path file = dir.resolve("skin-" + owner + ".png");
      if (!Files.isRegularFile(file) || Files.size(file) > 262144) return;
      byte[] raw = Files.readAllBytes(file);
      var header = java.nio.ByteBuffer.wrap(raw);
      if (raw.length < 24 || header.getInt(16) != 64 || header.getInt(20) != 64) return;
      slim = Files.exists(dir.resolve("skin-" + owner + ".slim"));
      var image = class_1011.method_49277(raw);
      var texture = new class_1043(() -> "CzupaZ skin", image);
      mc.method_1531().method_4616(SKIN, texture);
      texture.method_4524();
      applied = true;
    } catch (Exception e) {
      System.err.println("CzupaZ: " + e.getClass().getSimpleName() + " loading local skin");
    }
  }

  public static class_8685 skin(UUID id, class_8685 previous) {
    var mc = class_310.method_1551();
    if (!applied
        || mc.field_1724 == null
        || !id.equals(mc.field_1724.method_5667())
        || !owner.equals(mc.method_1548().method_1676())) return previous;
    return menuSkin(previous);
  }
  static class_8685 menuSkin(class_8685 previous){
    if (!applied || !owner.equals(class_310.method_1551().method_1548().method_1676())) return previous;
    return new class_8685(
        new class_12079.class_12080(SKIN, ""),
        previous.comp_1627(),
        previous.comp_1628(),
        slim ? class_7920.field_41122 : class_7920.field_41123,
        false);
  }

  public static class_2561 label(UUID id, class_2561 original) {
    var me = class_310.method_1551().field_1724;
    if (original == null || (!(me != null && id.equals(me.method_5667())) && !peers.contains(id) && Cloud.look(id)==null))
      return original;
    return class_2561
        .method_43470("")
        .method_10852(class_2561.method_43470("\ue251").method_27694(s -> s.method_27704(FONT)))
        .method_27693(" ")
        .method_10852(original);
  }
}
