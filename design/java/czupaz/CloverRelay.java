package czupaz;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.*;
import net.minecraft.server.MinecraftServer;

// No name or identity is accepted from a client. Only the server's own connection list is used.
public final class CloverRelay implements ModInitializer {
  public record Badge(String signal) implements class_8710 {
    public static final class_8710.class_9154<Badge> ID =
        new class_8710.class_9154<>(class_2960.method_60655("czupazhud", "clover_v1"));
    static final class_9139<class_9129, Badge> CODEC =
        class_9139.method_56434(class_9135.field_48554, Badge::signal, Badge::new);

    public class_8710.class_9154<Badge> method_56479() {
      return ID;
    }
  }

  public record Dress(String signal) implements class_8710 {
    public static final class_8710.class_9154<Dress> ID =
        new class_8710.class_9154<>(class_2960.method_60655("czupazhud", "dress_v1"));
    static final class_9139<class_9129, Dress> CODEC =
        class_9139.method_56434(class_9135.field_48554, Dress::signal, Dress::new);

    public class_8710.class_9154<Dress> method_56479() {
      return ID;
    }
  }

  private static final java.util.Map<class_3244,String> looks=new java.util.WeakHashMap<>();
  private static final java.util.Map<class_3244,Long> updates=new java.util.WeakHashMap<>();
  static boolean valid(String code){
    if(code==null||code.length()!=10)return false;
    int[] limits={40,36,30,24,25};
    for(int j=0;j<5;j++){
      int id=code.charAt(j*2)-65,tint=code.charAt(j*2+1)-65;
      if(id<0||id>limits[j]||tint<0||tint>36)return false;
    }
    return true;
  }
  static String sanitize(String code){
    if(!valid(code))return null;
    // A user-supplied image and event-specific effects stay private.
    return (code.charAt(0)==105?"AA":code.substring(0,2))+code.substring(2,8)
      +(code.charAt(8)>85?"AA":code.substring(8));
  }
  public void onInitialize() {
    PayloadTypeRegistry.playC2S().register(Dress.ID,Dress.CODEC);
    ServerPlayNetworking.registerGlobalReceiver(Dress.ID,(msg,ctx)->{
      var player=ctx.player();var conn=player.field_13987;
      if(!ServerPlayNetworking.canSend(player,Badge.ID))return;
      String code=sanitize(msg.signal());
      if(code==null||code.equals(looks.get(conn)))return;
      long now=System.nanoTime();Long prior=updates.get(conn);
      if(prior!=null&&now-prior<500000000L)return;
      updates.put(conn,now);looks.put(conn,code);
      for(var other:ctx.server().method_3760().method_14571()){
        if(!ServerPlayNetworking.canSend(other,Badge.ID))continue;
        if(other!=player)ServerPlayNetworking.send(other,new Badge("@"+player.method_5667()+code));
      }
    });
    PayloadTypeRegistry.playS2C().register(Badge.ID, Badge.CODEC);
    S2CPlayChannelEvents.REGISTER.register(
        (h, s, server, channels) -> {
          if (channels.contains(Badge.ID.comp_2242()))
            server.execute(() -> sync(server, h.field_14140, true));
        });
    S2CPlayChannelEvents.UNREGISTER.register(
        (h, s, server, channels) -> {
          if (channels.contains(Badge.ID.comp_2242()))
            server.execute(() -> sync(server, h.field_14140, false));
        });
    ServerPlayConnectionEvents.JOIN.register(
        (h, s, server) -> {
          if (ServerPlayNetworking.canSend(h, Badge.ID)) sync(server, h.field_14140, true);
        });
    ServerPlayConnectionEvents.DISCONNECT.register(
        (h, server) -> sync(server, h.field_14140, false));
  }

  static void sync(MinecraftServer server, class_3222 user, boolean joined) {
    if (joined && !ServerPlayNetworking.canSend(user, Badge.ID)) return;
    if(!joined){looks.remove(user.field_13987);updates.remove(user.field_13987);}
    Badge update = new Badge((joined ? "+" : "-") + user.method_5667());
    for (var other : server.method_3760().method_14571()) {
      if (user == other || !ServerPlayNetworking.canSend(other, Badge.ID)) continue;
      ServerPlayNetworking.send(other, update);
      if (joined) {
        ServerPlayNetworking.send(user,new Badge("+"+other.method_5667()));
        String look=looks.get(other.field_13987);
        if(look!=null)ServerPlayNetworking.send(user,new Badge("@"+other.method_5667()+look));
      }
    }
  }
}
