package czupaz;
import java.util.*;
import java.awt.Color;
public final class Vanity {
 static final String[] groups={"Peleryny","Głowa","Plecy","Pety","Efekty"};
 static final String[][] designs={
 "Zorza|Zaćmienie|Szachownica|CzupaZ Galaxy|Inferno|Thunderstorm|Black Hole|Sakura|Ocean|Dark Angel|Cyberpunk|Dragon|Aurora|Samurai|Glitch|CzupaZ Exclusive|RGB|Kometa|Północ|Kaskada".split("[|]"),
 "Żabka|CzupaZ Crown|Mikołaj|Anielskie halo|Rogi|Kocie uszy|Słuchawki|Okulary|Czarodziej|Bandana Ninja|Samuraj|Mały smok".split("[|]"),
 "Anielskie|Smocze|Kryształowe|Mechaniczne|Plecak|Katana|Dwie katany|Kołczan|Gitara|Jetpack".split("[|]"),
 "Smoczek|Duszek|Latający kot|Feniks|Nietoperz|Galaretka|Kostka C|Sowa".split("[|]"),
 "CzupaZ Shadow|CzupaZ Soul|CzupaZ Glitch|CzupaZ Orbit|Świetliki|Ślad|Skok|Lądowanie|Aura|Spirala".split("[|]")};
 static final int[] start={0,40,76,106,130,155},base={0x24dba0,0xffcb43,0xef324f,0x9367ff,0xff5425,0x69beff,0x985aff,0xff88bb,0x18bee6,0xc3b7ff,0xf448ab,0xff6241,0x28ebcb,0xfa3040,0x4fffea,0x52e98d,0x7aff87,0x709aff,0x738bff,0xffb93c};
 static final String[] rarity={"Common","Rare","Epic","Legendary","Mythic"};
 static int group(int id){return id<40?0:id<76?1:id<106?2:id<130?3:4;}
 static final String[] events={"Błysk trafienia","Finał","Rozpad","Ślad zamachu","Pojawienie"};
 static final long[] until=new long[5];
 static void event(int index,int ms){until[index]=System.nanoTime()+ms*1000000L;}
 static int type(int id){if(id>=150)return id-140;int g=group(id);return (id-start[g])%designs[g].length;}
 static int variant(int id){if(id>=150)return 0;int g=group(id);return (id-start[g])/designs[g].length;}
 static String name(int id){if(id==38)return "First Release";if(id>=150)return events[id-150];return designs[group(id)][type(id)]+(variant(id)==1?" • Frost":variant(id)==2?" • Rose":"");}
 static int tier(int id){if(id==38)return 4;return (type(id)+variant(id)*2)%5;}
 static int rgb(int id){if(id==38)return 0x54f5be;if(id==43)return 0xffd965;return variant(id)==1?0x46c9ff:variant(id)==2?0xff648c:base[type(id)];}
 static String key(String p){return "closet."+p.toLowerCase(Locale.ROOT);}
 static String get(String p){
  if(p.length()==11&&p.charAt(0)=='@')return p.substring(1);
  String k=key(p),s=Frost.get(k);if(s.length()==10)return s;
  s=Frost.get("outfit."+p.toLowerCase(Locale.ROOT));StringBuilder b=new StringBuilder();
  for(int i=0;i<5;i++){int j=i<3&&s.length()==3?s.charAt(i)-49:-1;b.append((char)(65+(j>=0&&j<=2?j+1:0))).append('A');}
  Frost.cfg.setProperty(k,b.toString());return b.toString();
 }
 public static boolean replacesCape(String outfit){return outfit!=null&&pick(outfit,0)>=0;}
 static int pick(String p,int slot){int n=get(p).charAt(slot*2)-66;return n<0||n>=start[slot+1]-start[slot]?-1:start[slot]+n;}
 static int color(String p,int id){int c=get(p).charAt(2*group(id)+1)-65;return c==0?rgb(id):hue(c);}
 static int hue(int i){return Color.HSBtoRGB((i-1)/36f,.74f,1)&0xffffff;}
 static void change(String p,int id,int color){
  char[] a=get(p).toCharArray();
  if(id<0)Arrays.fill(a,'A');else{int g=group(id);a[2*g]=(char)(pick(p,g)==id&&a[2*g+1]==65+color?65:66+id-start[g]);a[2*g+1]=(char)(65+color);}
  Frost.cfg.setProperty(key(p),new String(a));Frost.save();
 }
 public interface Box{void draw(float x,float y,float z,float w,float h,float d,int rgb);}
 public interface Pose{void start(float x,float y,float z,float pitch,float yaw);void end();}
 static final Silk silk=new Silk();
 static long jump,land;
 static void move(double x,double y,double z,float yaw,boolean floor){
  if(floor!=silk.ground){if(floor)land=System.nanoTime();else if(y>0)jump=System.nanoTime();}
  silk.input((float)Math.hypot(x,z),(float)y,yaw,floor);
 }
 static boolean motion(){return !Frost.on("motionOff")&&!Frost.on("low")&&!Frost.on("stillWear");}
 static float sin(float v){return (float)Math.sin(v);}
 static float time(){return motion()?(float)((System.nanoTime()%62831853072L)*1e-9):0;}
 public static void render(String p,boolean crouch,float yaw,float pitch,boolean run,Pose pose,Box box){
  renderWith(silk,p,crouch,yaw,pitch,run,pose,box);
 }
 static void renderWith(Silk silk,String p,boolean crouch,float yaw,float pitch,boolean run,Pose pose,Box box){
  float t=time();
  if(pick(p,0)>=0)silk.draw(System.nanoTime(),crouch,run,motion(),pose,box);
  boolean fitting=silk.preview;
  for(int g=1;g<=4;g++){
   int id=pick(p,g);if(id<0)continue;
   boolean wing=g==2&&type(id)<4;
   if(!fitting&&id>=150&&System.nanoTime()>until[id-150])continue;
   if(!fitting&&g==4){int k=type(id);if(silk!=Vanity.silk&&(k==6||k==7||id>=150))continue;if(k==5&&silk.speed<.08f||k==6&&System.nanoTime()-jump>650000000L||k==7&&System.nanoTime()-land>650000000L)continue;}
   for(int s=1;s>=(wing?-1:1);s-=2){
    if(g==1)pose.start(0,crouch?4.2f:0,0,pitch*.017453293f,yaw*.017453293f);
    if(g==2)pose.start(wing?s*2:0,crouch?5:3,crouch?6:5,crouch?.5f:0,wing?-s*(.53f+.29f*sin(t*2.7f)+.05f*sin(t*5.4f)):0);
    if(g==3)pose.start(12+sin(t),-3+1.4f*sin(t*2),4+sin(t*2),0,.45f*sin(t));
    if(g==4)pose.start(0,9,0,0,0);
    shape(id,s,t,color(p,id),box);pose.end();
   }
  }
 }
 static int light(int c,float k){
  return ((int)((c>>16)*(1-k)+255*k)<<16)|((int)((c>>8&255)*(1-k)+255*k)<<8)|(int)((c&255)*(1-k)+255*k);
 }
 static int tone(int c,float k){return Math.min(255,(int)((c>>16)*k))<<16|Math.min(255,(int)((c>>8&255)*k))<<8|Math.min(255,(int)((c&255)*k));}
 static final int[] sides={-1,1};
 static void shape(int id,int s,float t,int c,Box b){
  int i=type(id),g=group(id),d=tone(c,.45f),w=0xf5faff,k=0x14162b;
  if(g==1){
   float f=.37f*sin(t*3);
   switch(i){
   case 0:b.draw(0,-8,0,10,2.4f,10,c);b.draw(0,-6.9f,-.5f,10.6f,.95f,11.3f,tone(c,1.3f));
    for(int n:sides){b.draw(n*3,-9.6f,-3,2.65f,2.5f,2.7f,c);b.draw(n*3,-9.6f,-4.4f,1.8f,1.8f,.3f,w);b.draw(n*3,-9.6f,-4.65f,.95f,1.3f,.23f,k);}break;
   case 1:b.draw(0,-10+f,0,9,1,9,c);for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)if(x*z!=0||x+z!=0)b.draw(x*4,-11+f,z*4,1.5f,x*z==0?3:2,1.5f,c);
    for(int n:sides){b.draw(.2f,-10+f+n*.8f,-5,1.6f,.55f,.5f,w);}b.draw(-.7f,-10+f,-5,.55f,2,.5f,w);break;
   case 2:b.draw(0,-8,0,9.7f,3,9.7f,c);b.draw(0,-6.9f,0,10.4f,1.7f,10.4f,w);b.draw(-1,-10,0,7,1.5f,7,c);b.draw(-3,-11,0,3,1.5f,3,d);b.draw(-4+f,-12,0,2.8f,2.8f,2.8f,w);break;
   case 3:
    for(int j=0;j<32;j++){
     float theta=(float)(Math.PI*j/16),x=5.1f*sin(theta),z=5.1f*sin(theta+1.5708f);
     float pulse=(1+sin(theta*2-t*3))*.5f;
     b.draw(x,-11.2f+f+z*.14f,z,1.14f,.55f,1.14f,tone(c,.87f+.28f*pulse));
     if(j%8==0)b.draw(x,-11.78f+f+z*.14f,z,.48f,.35f+pulse*.66f,.48f,w);
    }
    break;
   case 4:case 5:for(int n:sides)for(int j=0;j<4;j++)b.draw(n*(3+j*(i==4?.7f:.24f)),-8-j,-2,3-.63f*j,1.2f,2,j==3?w:c);break;
   case 6:b.draw(0,-8.8f,0,10,1,2,k);for(int n:sides){b.draw(n*5,-6,0,1,6,2,k);b.draw(n*5,-4,0,2,4,4,c);b.draw(n*6,-4,0,.4f,2,2,d);}break;
   case 7:b.draw(0,-4,-4.8f,10,.5f,1,c);for(int n:sides){b.draw(n*2.4f,-3.6f,-5,3.8f,2,1,k);b.draw(n*2.4f,-4,-5.55f,2,.4f,.1f,c);}break;
   case 8:b.draw(0,-8,0,14,.8f,14,d);for(int j=0;j<6;j++)b.draw(j*.45f,-9-j,0,8-j,1.1f,8-j,j==1?0xffc745:c);break;
   case 9:b.draw(0,-6,0,9.5f,2,9.5f,c);for(int n:sides)for(int j=0;j<9;j++){
     float u=j/8f;
     b.draw(2+n*u*1.6f+sin(t*3-u*3)*u,-6+j*(n==1?.68f:.42f)+u*sin(t*4-u*4)*.68f,5+u*5,1.4f,1.05f,1,j==7?w:tone(c,.7f+.25f*sin(t*2-u*3)));
    }break;
   case 10:b.draw(0,-1.7f,-4.6f,8.5f,3,1,k);for(int n:sides){b.draw(3*n,-2,-5.5f,2,3,1,c);b.draw(n,-2,-5.5f,.5f,2,1,w);}break;
   case 11:b.draw(0,-10,0,5,4,5,c);b.draw(0,-9,-3,3,2,3,d);for(int n:sides){b.draw(n,-10,-2.6f,.7f,.7f,.5f,w);b.draw(2*n,-12,1,1,2,1,w);b.draw(n*4,-10+f,0,3,1,4,c);}break;
   }
  }else if(g==2){
   if(i<4){
    for(int j=0;j<12;j++){
     float u=j/11f,x=s*(.6f+1.14f*j);
     float wave=sin(2.7f*t-u*1.35f),ridge=-9.5f*sin(u*1.88f)+u*wave*1.35f;
     float z=u*u*(1.9f+wave),length=(1-u)*7+5.1f+sin(u*3.14f)*3.1f;
     int pale=light(c,.52f), tip=light(c,.84f);
     if(i==0){
      float feather=length-(j%2)*.85f;
      b.draw(x,ridge+feather*.45f,z,1.32f,feather*.9f,1.04f,light(c,.32f+.4f*u));
      b.draw(x+.25f*s,ridge+feather*.88f,z+.13f,.91f,feather*.31f,.68f,tip);
      b.draw(x,ridge+1.55f,z+.57f,1.36f,3.8f+(j%3)*.65f,.7f,light(c,.76f));
      b.draw(x,ridge+.7f,z-.55f,1.33f,2.4f,.55f,pale);
     }else if(i==1){
      float h=length-(float)Math.abs(Math.sin(j*Math.PI/4))*3;
      b.draw(x,ridge+h/2,z,1.35f,h,.6f,tone(c,.65f+.33f*u));
      if(j%4==0||j==11)b.draw(x,ridge+h/2,z,1.22f,h+1.3f,1.2f,d);
      b.draw(x,ridge,z,1.48f,1.82f,1.42f,d);
      if(j==9)b.draw(x,ridge-1.6f,z,.86f,2.6f,1,tip);
     }else if(i==2){
      float h=length-.8f*(j%3);
      b.draw(x,ridge+h*.45f,z,1.2f,h,.96f,tone(c,.58f+.4f*u));
      b.draw(x,ridge+h*.24f,z+.5f,.69f,h*.77f,.31f,pale);
      b.draw(x,ridge+h*.89f,z,.71f,2.54f,.65f,tip);
     }else{
      b.draw(x,ridge,z,1.57f,2.42f,1.75f,k);
      b.draw(x,ridge,z+.9f,1.31f,.53f,.31f,c);
      if(j%2==1){b.draw(x,ridge+length*.4f,z,1.93f,length*.77f,1.21f,d);
       b.draw(x,ridge+length*.48f,z+.67f,.57f,length*.55f,.39f,pale);}
     }
    }
   }
   if(i==4){b.draw(0,4,0,9,10,5,c);b.draw(0,6,3,7,4,2,d);b.draw(0,4,4,2,2,1,w);}
   if(i==5||i==6)for(int n:sides)if(n==1||i==6)for(int j=0;j<18;j++)b.draw(n*(j-8)*.72f,j-5,n,1.4f,1.2f,1,j<4?c:j==4?0xffda73:w);
   if(i==7){b.draw(2,5,0,5,10,4,d);for(int j=0;j<3;j++){b.draw(j*1.5f,-1-j,0,.6f,7,1,w);b.draw(j*1.5f,-4-j,0,1,2,2,c);}}
   if(i==8){b.draw(0,6,0,8,6,2,c);b.draw(0,3,0,6,4,2,c);b.draw(0,4,1.2f,3,3,1,k);b.draw(0,-2,0,1.5f,10,1,d);}
   if(i==9)for(int n:sides){b.draw(n*3,3,0,4,10,4,d);b.draw(n*3,3,1,4,6,4,c);b.draw(n*3,9,0,2,3+sin(t*9),2,0xffab45);}
  }else if(g==3){
   b.draw(0,0,0,5,i==5?4+sin(t*3):5,5,c);
   for(int n:sides){
    b.draw(n,0,-2.6f,.8f,1,.4f,k);
    if(i==2||i==4||i==0||i==7)b.draw(n*1.7f,-3,0,1.5f,2,1.8f,d);
    if(i!=5&&i!=6&&i!=1)b.draw(n*4,sin(t*6),0,3.5f,1.5f,3,d);
    if(i==1)b.draw(n*1.6f,2.8f,0,1.5f,1.5f,5,c);
    if(i==6)b.draw(0,n*1.4f,2.55f,2.8f,.8f,.3f,w);
   }
   if(i==6)b.draw(1.3f,0,2.55f,.8f,3,.3f,w);
   if(i==0||i==3||i==7)b.draw(0,1,-3,2,1,i==0?3:1,0xffb437);
   if(i==2)b.draw(0,0,-2.8f,.7f,.5f,.5f,0xff82ac);
  }else if(g==4){
   if(i==1){b.draw(9,-6,6,4,4,4,c);b.draw(9,0,6,5,8,3,d);for(int n:sides)b.draw(9+n*2,5+sin(t*4)*n,6,2,4,2,c);return;}
   int count=i==3?3:14;
   for(int j=0;j<count;j++){
    float a=t*2+j*6.283185f/count,r=i==6||i==7?6+(t*8)%5:10,x=r*sin(a),z=r*sin(a+1.5708f),y=sin(a*2)*4;
    if(i==0){x*=.6f;z*=.6f;y=12-(j*5+t*9)%21;}
    if(i==2)y=(int)(sin(t*12+j)*8);
    if(i==5){y=13;x*=.32f;z=3+j;}
    if(i==6||i==7)y=13;
    if(i==9)y=j-7;
    if(i==10){x=sin(a)*6;y=sin(a+1.57f)*6-5;z=-13;}
    if(i==11){y=-8-j%4*2+sin(t*8);x*=.72f;z*=.72f;}
    if(i==12){y=12-(j*5+t*20)%26;z*=.65f;}
    if(i==13){float arc=j*.14f+t%1;x=-5+sin(arc)*9;z=-4-sin(j*.16f)*11;y=-10+j;}
    if(i==14){y=14-(j*4+t*19)%28;}

    float size=i==3?2:i==0?1.8f:.8f;
    b.draw(x,y,z,i==2?4:size,i==3?3:size,size,i==0?(variant(id)==0?0x282338:d):j%2==0?c:tone(c,.65f));
   }
  }
 }
}
