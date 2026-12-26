package czupaz;
import net.minecraft.*;
import com.google.gson.*;
import java.util.*;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import java.security.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;
import java.io.*;

final class Cloud {
 static final ExecutorService queue=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"CzupaZ cosmetics");t.setDaemon(true);return t;});
 static class Net {static final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6)).followRedirects(HttpClient.Redirect.NEVER).build();}
 static volatile String message="";
 static volatile boolean busy,reading;
 static volatile Map<UUID,String> cache=Map.of();
 static volatile long expires;
 static int epoch,confirm;
 static long next,until;
 static String url(){String u=System.getProperty("czupaz.api","");return u.matches("https://[a-z0-9-]+[.][a-z0-9-]+[.]workers[.]dev")?u:"";}
 static String status(){return message.isEmpty()?(url().isEmpty()?"Brak adresu API w tej kompilacji":"CzupaZ Cloud • adres skonfigurowany"):message;}
 static String pref(class_310 mc){return "sync283."+mc.method_1548().method_44717();}
 static boolean automatic(class_310 mc){return Frost.on(pref(mc));}
 static volatile String last="",pending="";
 static volatile long due,retry;
 static long check;
 static void menu(class_310 mc){
  long now=System.currentTimeMillis();
  if(busy||now<check||mc.field_1687!=null)return;
  check=now+250;
  if(!automatic(mc)||url().isEmpty())return;
  var session=mc.method_1548();
  String code=CloverRelay.sanitize(Vanity.get(session.method_1676()));
  if(code==null||session.method_44717()==null)return;
  String item=pref(mc)+"/"+code;
  if(!item.equals(pending)){pending=item;due=now+1700;return;}
  if(now<due||now<retry||item.equals(last))return;
  action(mc,109);
 }
 static synchronized void clear(){epoch++;cache=Map.of();expires=0;next=0;}
 static String look(UUID id){return id!=null&&System.nanoTime()<expires?cache.get(id):null;}
 static String key(UUID id){return id.toString().replace("-","");}
 static JsonObject post(String server,String path,JsonObject data)throws Exception{
  var req=HttpRequest.newBuilder(URI.create(server+path)).timeout(Duration.ofSeconds(13)).header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(data.toString())).build();
  var res=Net.http.send(req,HttpResponse.BodyHandlers.ofInputStream());
  try(var stream=res.body()){
   if(res.statusCode()!=200)throw new IOException("HTTP "+res.statusCode());
   byte[] b=stream.readNBytes(8193);if(b.length>8192)throw new IOException();
   return JsonParser.parseString(new String(b,StandardCharsets.UTF_8)).getAsJsonObject();
  }
 }
 static void action(class_310 mc,int n){
  if(busy)return;
  String server=url();
  if(server.isEmpty()){message="Brak adresu API w tej kompilacji";return;}
  if(n==105){
   boolean enable=!automatic(mc);
   Frost.cfg.setProperty(pref(mc),""+enable);
   if(enable){Frost.cfg.setProperty("cloudRead","true");Frost.cfg.setProperty("hidePeers","false");}
   Frost.save();clear();last=pending="";retry=0;confirm=0;
   message=enable?"Synchronizacja włączona":"Automatyczna publikacja wyłączona";return;
  }
  if(n==106){Frost.cfg.setProperty("cloudRead",""+!Frost.on("cloudRead"));Frost.save();clear();message="";confirm=0;return;}
  if(n==108&&(confirm!=n||System.currentTimeMillis()>until)){confirm=n;until=System.currentTimeMillis()+8000;message="Kliknij ponownie, aby usunąć";return;}
  if(n==108){Frost.cfg.setProperty(pref(mc),"false");Frost.save();last=pending="";}
  confirm=0;
  var session=mc.method_1548();var id=session.method_44717();String name=session.method_1676();
  String code=n==108?"delete":CloverRelay.sanitize(Vanity.get(name));
  if(code==null||id==null){message="Sprawdź konto i załóż strój";return;}
  String item=pref(mc)+"/"+code;
  retry=System.currentTimeMillis()+60000;
  var service=mc.method_73361().comp_837();
  busy=true;message="Potwierdzanie konta...";
  queue.execute(()->{
   try{
    var data=new JsonObject();data.addProperty("id",key(id));data.addProperty("name",name);data.addProperty("code",code);
    String challenge=post(server,"/begin",data).get("challenge").getAsString();
    if(!challenge.matches("[0-9a-f]{64}"))throw new IOException();
    byte[] b=new byte[32];new SecureRandom().nextBytes(b);var hex=HexFormat.of();String random=hex.formatHex(b);
    String hash=hex.formatHex(MessageDigest.getInstance("SHA-256").digest(("CzupaZ-v1/"+challenge+"/"+random).getBytes(StandardCharsets.UTF_8))).substring(0,40);
    if(mc.method_1548()!=session||!(mc.field_1755 instanceof class_442)){message="Wróć do menu, aby wznowić synchronizację";retry=0;return;}
    service.joinServer(id,session.method_1674(),hash);
    var answer=new JsonObject();answer.addProperty("challenge",challenge);answer.addProperty("random",random);
    if(!post(server,"/finish",answer).get("ok").getAsBoolean())throw new IOException();
    last=n==108?"":item;retry=System.currentTimeMillis()+8000;
    message=n==108?"Usunięto z API":"Opublikowano na 30 dni";
   }catch(Exception e){message="Błąd zapisu. Sprawdź konto i API";}finally{busy=false;}
  });
 }
 static void tick(class_310 mc){
  if(reading||!Frost.on("cloudRead")||Frost.on("hidePeers")||System.currentTimeMillis()<next)return;
  String server=url();var network=mc.method_1562();if(server.isEmpty()||network==null)return;
  var ids=new ArrayList<UUID>();
  for(var player:network.method_2880()){
   UUID id=player.method_2966().id();
   if(id!=null&&!id.equals(mc.method_1548().method_44717()))ids.add(id);
  }
  if(ids.isEmpty()){clear();return;}
  next=System.currentTimeMillis()+45000;int generation=epoch;reading=true;
  queue.execute(()->{
   try{
    var result=new HashMap<UUID,String>();
    for(int i=0;i<ids.size();i+=64){
     synchronized(Cloud.class){if(epoch!=generation)return;}
     var group=ids.subList(i,Math.min(ids.size(),i+64));
     var data=new JsonObject();var array=new JsonArray();for(UUID id:group)array.add(key(id));data.add("ids",array);
     var rows=post(server,"/lookup",data).getAsJsonObject("outfits");
     for(UUID id:group)if(rows.has(key(id))){
      String value=CloverRelay.sanitize(rows.get(key(id)).getAsString());if(value!=null)result.put(id,"@"+value);
     }
    }
    synchronized(Cloud.class){if(epoch==generation){cache=Map.copyOf(result);expires=System.nanoTime()+120000000000L;}}
   }catch(Exception e){if(!busy)message="Błąd odczytu API";}finally{reading=false;}
  });
 }
}
