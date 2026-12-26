package czupaz;
import java.io.*;
import java.awt.image.*;
import java.util.*;
import javax.imageio.ImageIO;
import net.minecraft.*;
class Live {
 static final class_2960 id=class_2960.method_60655("czupazhud","silk_live");
 static class_1043 tex;static class_1011 pixels;static int last=-1,shade,size;static long frame=-1;
 static final File dir=new File("config/czupaz/cape");
 static File[] files;static BufferedImage sheet;static int frames;
 static synchronized boolean load(){
  pending=null;return readFiles();}
 static boolean readFiles(){
  dir.mkdirs();sheet=null;last=-1;
  files=dir.listFiles(f->f.getName().endsWith(".png")&&f.isFile()&&f.length()<16777216);
  if(files==null||files.length==0)return false;
  Arrays.sort(files);return true;
 }
 static int rate(){return "60".equals(Frost.get("rate"))?60:"24".equals(Frost.get("rate"))?24:30;}
 static int res(){int n=512;try{n=Integer.parseInt(Frost.get("res"));}catch(Exception ignore){}return n==64||n==256||n==1024||n==2048?n:512;}
 static java.util.concurrent.CompletableFuture<int[]> pending;
 static int pi,pc,pn;static long pt;
 static class_2960 texture(int index,int color,class_2960 fallback){
  int n=Frost.on("low")?256:res();
  long tick=Vanity.motion()?System.nanoTime()/(1000000000L/rate()):0;
  if(index==last&&frame==tick&&color==shade&&size==n&&tex!=null)return id;
  if(pending!=null&&pending.isDone()){
   int[] data=pending.getNow(null);pending=null;
   if(data!=null&&pi==index&&pc==color&&pn==n){
   if(tex==null||size!=n){
    pixels=new class_1011(n,n/2,false);tex=new class_1043(()->"CzupaZ Silk",pixels);
    class_310.method_1551().method_1531().method_4616(id,tex);size=n;
   }
   for(int y=0,i=0;y<n/2;y++)for(int x=0;x<n;x++)pixels.method_61941(x,y,data[i++]);
   tex.method_4524();last=index;frame=pt;shade=color;

   }
  }
  if(pending==null&&(index!=last||frame!=tick||color!=shade||size!=n)){
   pi=index;pc=color;pn=n;pt=tick;
   pending=java.util.concurrent.CompletableFuture.supplyAsync(()->prepare(index,color,n,tick));
  }
  return index==last&&shade==color&&tex!=null?id:fallback;
 }
 static synchronized int[] prepare(int index,int color,int n,long tick){
  boolean custom=index==39;
  try{
   BufferedImage src;
   if(custom&&files==null)readFiles();
   if(custom&&files!=null&&files.length>0){
    File f=files[(int)Math.floorMod(tick,files.length)];
    if(sheet==null||files.length>1){
     try(var stream=ImageIO.createImageInputStream(f)){
      var reader=ImageIO.getImageReaders(stream).next();
      try{reader.setInput(stream);if(reader.getWidth(0)>2048||reader.getHeight(0)>16384||(long)reader.getWidth(0)*reader.getHeight(0)>8388608)throw new IOException();sheet=reader.read(0);}finally{reader.dispose();}
     }
    }
    frames=1;
    if(f.getName().startsWith("sheet-"))frames=Math.max(1,Math.min(sheet.getHeight(),Integer.parseInt(f.getName().substring(6,f.getName().length()-4))));
    int h=sheet.getHeight()/frames;src=sheet.getSubimage(0,h*(int)Math.floorMod(tick,frames),sheet.getWidth(),h);
   }else{
    var a=Prints.paint(index,color,(float)(Math.floorMod(tick,rate()*6)*Math.PI*2/(rate()*6)),n);
    src=a.getSubimage(0,0,n*5/8,n/2);
   }
   var img=Prints.wrap(src,n);return ((DataBufferInt)img.getRaster().getDataBuffer()).getData();
  }catch(Exception e){files=new File[0];sheet=null;System.err.println("CzupaZ PNG: "+e);return null;}
 }
}
