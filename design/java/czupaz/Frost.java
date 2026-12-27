package czupaz;
import java.io.*;
import java.util.*;
import java.net.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;

public abstract class Frost {
 static final boolean streamer=Files.isRegularFile(Paths.get("czupaz-streamer.on"));
 static final Path FILE=Paths.get("config","czupaz","menu.properties");
 static final Properties cfg=new Properties();
 static final String extra="ĄĆĘŁŃÓŚŹŻąćęłńóśźż•—…";
 static String get(String k){return cfg.getProperty(k,"");}
 static boolean on(String k){return "true".equals(get(k));}
 static void save(){
  try{Files.createDirectories(FILE.getParent());Path t=Files.createTempFile(FILE.getParent(),"menu",".tmp");
   try(OutputStream os=Files.newOutputStream(t)){cfg.store(os,"CzupaZ menu 2.4 - https links only");}
   Files.move(t,FILE,StandardCopyOption.REPLACE_EXISTING);
  }catch(Exception e){System.err.println("CzupaZ menu: "+e);}
 }
 static {
  try(InputStream is=Files.newInputStream(FILE)){cfg.load(is);}catch(Exception e){}
  if(!cfg.containsKey("website")){cfg.setProperty("website","");cfg.putIfAbsent("discord","");save();}
 }
 public static void joined(String name,String address){
  if(address==null||address.trim().isEmpty()||address.equals(get("last")))return;
  cfg.setProperty("last",address);cfg.setProperty("server",name==null?address:name);save();
 }
 static String target(){return get("pin").isEmpty()?get("last"):get("pin");}
 static String server(){return get("pin").isEmpty()?get("server"):get("pinnedName");}
 static boolean valid(String k){
  if(get(k).isEmpty())return false;try{URI u=new URI(get(k));return "https".equals(u.getScheme())&&u.getHost()!=null&&u.getUserInfo()==null;}catch(Exception e){return false;}
 }
 static int read(DataInputStream s)throws Exception{int n=0;for(int j=0;j<5;j++){int b=s.readUnsignedByte();n|=(b&127)<<(7*j);if(b<128)return n;}throw new IOException();}
 static void write(DataOutputStream s,int n)throws IOException{while((n&~127)!=0){s.writeByte(n|128);n>>>=7;}s.writeByte(n);}
 static int latency(String address)throws Exception{
  URI u=new URI("mc://"+address);String host=u.getHost();int port=u.getPort()<0?25565:u.getPort();
  if(host==null||host.length()>255)return -1;
  try(Socket s=new Socket()){
   s.connect(new InetSocketAddress(host,port),1800);s.setSoTimeout(1800);s.setTcpNoDelay(true);
   DataInputStream in=new DataInputStream(s.getInputStream());DataOutputStream out=new DataOutputStream(s.getOutputStream());
   ByteArrayOutputStream b=new ByteArrayOutputStream();DataOutputStream packet=new DataOutputStream(b);
   packet.writeByte(0);write(packet,-1);byte[] addr=host.getBytes(StandardCharsets.UTF_8);write(packet,addr.length);packet.write(addr);packet.writeShort(port);packet.writeByte(1);
   write(out,b.size());out.write(b.toByteArray());out.writeShort(256);out.flush();
   int size=read(in);if(size<2||size>1048576||read(in)!=0)return -1;
   int len=read(in);if(len<0||len>size)return -1;in.readFully(new byte[len]);
   long start=System.nanoTime();out.writeByte(9);out.writeByte(1);out.writeLong(start);out.flush();
   if(read(in)!=9||read(in)!=1||in.readLong()!=start)return -1;
   return (int)Math.max(1,(System.nanoTime()-start)/1000000);
  }
 }
 volatile String ping="...";volatile boolean pending;String checked="";long check;
 void query(final String address){
  if(pending||address.isEmpty()||address.equals(checked)&&System.nanoTime()-check<12000000000L)return;
  pending=true;checked=address;check=System.nanoTime();ping="...";
  Thread worker=new Thread(()->{try{int n=latency(address);ping=n<0?"—":n+" ms";}catch(Exception e){ping="—";}finally{pending=false;}},"CzupaZ server status");worker.setDaemon(true);worker.start();
 }
 Closet closet=new Closet();
 void face(int x,int y,int w,int h,int u,int v,int sw,int sh){rect(x,y,w,h,0xff5796ca);}
 boolean nativeSkin(int x,int y,float z,float angle){return false;}
 boolean fabricPreview(int id,int color,int x,int y,int w,int h){return false;}
 boolean autoSync(){return false;}
 void cloud(int n){} String cloudStatus(){return "";}
 boolean primary(){return false;}
 void reload(){}
 protected abstract void draw(int texture,int x,int y,int w,int h,int u,int v,int sw,int sh,int alpha);
 protected abstract void head(int x,int y,int size);
 protected abstract void skin(int x,int y,int w,int h);
 protected abstract void action(int n);
 protected abstract void rect(int x,int y,int w,int h,int c);
 protected abstract void dot(int x,int y,int s,int color);
 protected abstract void link(String url);
 protected void browse(String s){try{java.awt.Desktop.getDesktop().browse(URI.create(s));}catch(Exception e){tell("Nie można otworzyć przeglądarki");}}
 void part(int x,int y,int w,int h,int u,int v,int depth){}
 void body(int x,int y){part(x-28,y+140,4,12,4,20,4);part(x,y+140,4,12,20,52,4);part(x-56,y+56,4,12,44,20,4);part(x-28,y+56,8,12,20,20,4);part(x+28,y+56,4,12,36,52,4);part(x-28,y,8,8,8,8,8);}
 protected String player=""; protected boolean accounts,hasPacks,access=true,allowed=true;
 protected String version;
 int W,H,mx,my,hover=-1,page,pressed=-1,alpha=255,focus=-1;
 boolean low,anim;String toast="";long until,start,last,clickAt;
 final float[] heat=new float[128];
 final int[][] hits=new int[128][4];
 final boolean[] visible=new boolean[128];
 final String[] tips=new String[128];
 static final int[] widths={440,214,52,280,340,520,166};
 static int glyph(char c){if(c>=32&&c<=126)return c-32;int n=extra.indexOf(c);return n<0?31:95+n;}
 void sprite(int i,int x,int y,int w,int h,int opacity){
  int[] r=UV.box[i];if(opacity>0&&w>0&&h>0)draw(0,x,y,w,h,r[0],r[1],r[2],r[3],opacity);
 }
 void text(String s,int x,int y,int size,int limit,int opacity){
  if(s==null)return;
  if(s.indexOf("§")>=0)s=s.replaceAll("§.","");if(s.length()>52)s=s.substring(0,51)+"…";
  int n=0;for(int i=0;i<s.length();i++)n+=UV.widths[glyph(s.charAt(i))];
  double scale=Math.min(size/36.,limit/(double)Math.max(1,n)),a=x-n*scale/2;
  for(int i=0;i<s.length();i++){
   int k=glyph(s.charAt(i));if(k!=0)sprite(46+k,(int)Math.round(a-2*scale),y-(int)Math.round(26*scale),(int)Math.round(46*scale),(int)Math.round(52*scale),opacity);
   a+=UV.widths[k]*scale;
  }
 }
 void glass(int kind,int x,int y,int w,int h,int opacity){sprite(2+kind*4+(low?3:0),x,y,w,h,opacity);}
 double dt;
 static final int[] footer={10,8,9,12,11};
 final boolean discord=valid("discord"),site=valid("website");
 void button(int id,int kind,int x,int y,String label,int icon,String tip){
  int w=widths[kind],h=kind==2?52:60;
  visible[id]=true;tips[id]=tip;
  int[] r=hits[id];r[0]=x;r[1]=y;r[2]=w;r[3]=h;
  boolean hot=mx>=x&&mx<x+w&&my>=y&&my<y+h;
  if(hot)hover=id;
  float z=heat[id]=(float)Math.max(0,Math.min(1,anim?heat[id]+(hot?dt:-dt)/.18:hot?1:0));
  double m=1-Math.pow(1-z,3);
  double k=1+.03*m;
  if(pressed==id&&anim)k-=(k-.97)*Math.sin(Math.PI*Math.min(1,(System.nanoTime()-clickAt)*1e-9/.15));
  int cx=x+w/2,cy=y+h/2;
  w=(int)Math.round(w*k);h=(int)Math.round(h*k);x=cx-w/2;y=cy-h/2;
  glass(kind,x,y,w,h,alpha);
  if(m>0)sprite(2+kind*4+(id==5?2:1),x,y,w,h,(int)(alpha*m));
  if(icon>=0){
   int s=(int)(24*k);sprite(30+icon,label.isEmpty()?cx-s/2:x+19,cy-s/2,s,s,alpha);
  }
  if(!label.isEmpty())text(label,cx+(icon>=0?5:0),cy,(int)Math.round((kind==0?21:18)*k),w-(icon>=0?78:20),alpha);
 }
 void row(int id,int y,String label,int icon){button(id,0,W/2-220,y,label,icon,null);}
 void tell(String s){toast=s;until=System.nanoTime()+3300000000L;}
 int at(int x,int y){for(int i=visible.length-1;i>=0;i--){int[] r=hits[i];if(visible[i]&&x>=r[0]&&y>=r[1]&&x<r[0]+r[2]&&y<r[1]+r[3])return i;}return -1;}
 public void click(int x,int y,int key){
  int id=at(x,y);
  if(key==1&&id==2&&!target().isEmpty()){
   boolean add=get("pin").isEmpty();cfg.setProperty("pin",add?get("last"):"");cfg.setProperty("pinnedName",add?get("server"):"");save();tell(add?"Serwer przypięty":"Odpięto serwer");return;
  }
  if(page==6&&key==0&&id==49){closet.click(this,id);return;}
  if(key!=0||pressed>=0)return;
  if(id<0){if(page==1)page=0;return;}
  pressed=id;clickAt=System.nanoTime();if(!anim)tick();
 }
 public void tick(){
  if(pressed<0||anim&&System.nanoTime()-clickAt<145000000L)return;
  int n=pressed;pressed=-1;
  if((n==1||n==2||n==6)&&!allowed){tell("Multiplayer jest zablokowany dla tego konta");return;}
  if(n==21){closet=new Closet();page=6;start=0;return;}
  if(n>=22){closet.click(this,n);return;}
  if(n==10&&!access){page=5;start=0;return;}
  if(n==3||n==7||n==9||n==14||n==18){
   page=n==3?2:n==7?(page==1?0:1):n==9?3:n==18?4:0;start=0;return;
  }
  if(n==11||n==12){String key=n==11?"discord":"website";if(valid(key))link(get(key));return;}
  if(n>=15&&n<=17){
   String key=n==15?"sky":n==16?"motionOff":"low";cfg.setProperty(key,""+!on(key));save();return;
  }
  if(n==2&&target().isEmpty())n=1;
  try{action(n);}catch(Exception|LinkageError e){tell("Nie udało się otworzyć ekranu");e.printStackTrace();}
 }
 public void frame(int w,int h,int a,int b){
  long now=System.nanoTime();
  if(start==0||now-last>500000000L)start=now;
  dt=Math.max(0,Math.min(.1,(now-last)*1e-9));last=now;
  W=w;H=h;mx=a;my=b;Arrays.fill(visible,false);hover=-1;
  low=on("low");anim=!low&&!on("motionOff");
  double time=now*1e-9,progress=anim?1-Math.pow(1-Math.min(1,(now-start)*1e-9/.22),3):1;
  alpha=(int)(255*progress);
  int cx=w/2,cy=h/2+(int)((1-progress)*24),top=cy-66;
  int m=anim?38:0,bw=Math.max(w+m,(int)Math.ceil((h+m)*16./9)),bh=(int)Math.ceil(bw*9./16);
  draw(on("sky")?2:1,(w-bw)/2+(int)((.5-a/(double)w)*m*.88),(h-bh)/2+(int)((.5-b/(double)h)*m*.77),bw,bh,0,0,0,0,255);
  if(!low)draw(3,0,0,w,h,0,0,0,0,255);
  if(anim)for(int i=0;i<Math.min(160,w/13);i++){
   int x=(int)((i*147.317+32*Math.sin(i+time*.33)+w)%w),y=(int)((i*97.33+time*(17+i%37))%(h+6))-3;
   dot(x,y,2+i%4,((55+i*67%150)<<24)|0xffffff);
  }
  if(page!=6){
  button(21,1,30,28,"Kosmetyki",6,null);
  sprite(0,cx-108,top-244+(anim?(int)Math.round(Math.sin(time*1.35)*5):0),216,216,alpha);
  sprite(1,cx-154,top-67,308,39,alpha);
  }
  if(page==0||page==1){
   row(0,top,"Singleplayer",0);row(1,top+70,"Multiplayer",1);
   row(2,top+140,"Quick Join",2);row(3,top+210,"Client Settings",3);
   button(4,1,cx-220,top+280,"Options",4,null);button(5,1,cx+6,top+280,"Quit Game",5,null);
   button(6,6,cx-83,top+358,"Realms",6,"Minecraft Realms");
  }else if(page==2){
   row(13,top,"Moduły",3);
   row(15,top+70,"Tło   /   "+(on("sky")?"Panorama":"Zimowa zorza"),0);
   if(!low)row(16,top+140,"Animacje   /   "+(anim?"Włączone":"Wyłączone"),2);
   row(17,top+(low?140:210),"Low Performance Mode   /   "+(low?"ON":"OFF"),4);
   if(hasPacks)row(19,top+(low?210:280),"Paczki zasobów",1);
   button(14,6,cx-83,top+((low?210:280)+(hasPacks?70:0)),"Wróć",15,null);
  }else if(page==3){
   String[] lines={"CzupaZ Client  1.0.0-rc1",primary()?"155 darmowych kosmetyków":"150 darmowych kosmetyków","Fizyka materiału i zestawy","Osobny strój dla każdego nicku"};
   for(int i=0;i<4;i++){glass(0,cx-220,top+i*62,440,60,alpha);text(lines[i],cx,top+30+i*62,19,400,alpha);}
   button(14,6,cx-83,top+264,"Wróć",15,null);
  }else if(page==5){
   if(!low)row(16,top,"Animacje   /   "+(anim?"Włączone":"Wyłączone"),2);
   row(17,top+(low?0:70),"Low Performance Mode   /   "+(low?"ON":"OFF"),4);
   button(14,6,cx-83,top+(low?70:140),"Wróć",15,null);
  }else if(page==6){
   closet.draw(this,cx,cy);
  }else{
   glass(3,cx-140,top,280,310,alpha);skin(cx-92,top+6,184,295);
   button(14,6,cx-83,top+325,"Wróć",15,null);
  }
  button(7,3,w-310,28,"",-1,"Konto gracza");
  if(!streamer)head(w-293,41,34);text(streamer?"Gracz":player,w-204,58,18,134,alpha);sprite(43,w-127,52,12,12,alpha);sprite(40,w-82,48,20,20,alpha);
  if(page==1){
   button(18,3,w-310,98,"Podgląd 3D",6,null);
   if(accounts)button(20,3,w-310,166,"Zmień konto",3,null);
  }
  text("CzupaZ Client   1.0.0-rc1",144,h-64,18,222,alpha);
  text("Minecraft "+version,144,h-36,16,232,(int)(alpha*.78));
  int right=w-82;
  for(int i:footer){
   if(i==11&&!discord||i==12&&!site)continue;
   button(i,2,right,h-83,"",i==10?9:i==8?8:i==9?7:i==12?12:11,i==10?"Dostępność":i==8?"Język":i==9?"Historia zmian":i==12?"Strona WWW":"Discord");
   right-=62;
  }
  if(hover==2){
   String s="Odwiedź serwer, aby zapisać go tutaj";
   if(!target().isEmpty()){query(target());s=server()+"  •  "+ping+"  /  PPM: "+(get("pin").isEmpty()?"przypnij":"odepnij");}
   int xx=w>=1560?cx+233:cx-260,yy=w>=1560?top+140:top-65;
   int kind=w>=1560?3:5;glass(kind,xx,yy,widths[kind],60,255);text(s,xx+widths[kind]/2,yy+30,17,widths[kind]-24,255);
  }else if(hover>=0&&tips[hover]!=null&&!(page==1&&hover==7)){
   int yy=hover==7?96:hover==6?top+291:h-152;
   int xx=hover==6?cx-107:hover==7?w-245:Math.min(w-228,hits[hover][0]-81);glass(1,xx,yy,214,60,255);text(tips[hover],xx+107,yy+30,17,192,255);
  }
  if(now<until){glass(5,cx-260,25,520,60,255);text(toast,cx,55,18,488,255);}
 }
}
