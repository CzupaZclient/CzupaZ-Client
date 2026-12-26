package czupaz;
import net.minecraft.*;
import org.lwjgl.glfw.GLFW;
public class Dance extends class_437{
 static int choice=-1;
 static long start;
 static boolean held;
 static class_1309 victim;
 static int prev,watch;
 static class_746 player;
 static void events(class_746 me){
  if(me!=player){player=me;prev=me.method_6083();victim=null;Vanity.event(4,1800);}
  if(me.field_6213>0)Vanity.event(2,450);
  if(me.field_6251>0)Vanity.event(3,120);
  if(me.method_6083()!=prev){prev=me.method_6083();victim=me.method_6052();watch=12;if(victim!=null)Vanity.event(0,320);}
  if(victim!=null){
   if(victim.method_6032()<=0){Vanity.event(1,1050);victim=null;}
   else if(--watch<=0)victim=null;
  }
 }
 static String[] labels={"Taniec","Machanie","Salto","Dab","Siad","Leżenie","Pompki","Klaskanie","Facepalm","Obrót ręki"};
 Dance(){super(class_2561.method_43470("CzupaZ • Emotki"));}
 public static void tick(class_310 mc){
  Badges.share(mc);events(mc.field_1724);
  int key=Closet.opt("emoteKey","V").charAt(0);
  boolean down=key>=65&&key<=90&&GLFW.glfwGetKey(mc.method_22683().method_4490(),key)==1;
  if(down&&!held&&mc.field_1755==null)mc.method_1507(new Dance());
  held=down;
 }
 public boolean method_25421(){return false;}
 int hover=-1;
 public void method_25394(class_332 g,int x,int y,float dt){
  int w=g.method_51421(),h=g.method_51443(),mx=w/2,my=h/2;
  var m=g.method_51448();m.pushMatrix();m.translate(mx,my);
  float zoom=Math.min(w/420f,h/360f);m.scale(zoom);
  hover=-1;var font=class_310.method_1551().field_1772;
  for(int j=0;j<=10;j++){
   double a=j*Math.PI/5;int xx=j==10?0:(int)(150*Math.sin(a)),yy=j==10?0:(int)(-136*Math.cos(a));
   boolean hot=Math.abs((x-mx)/zoom-xx)<41&&Math.abs((y-my)/zoom-yy)<15;
   if(hot)hover=j;
   g.method_25294(xx-41,yy-15,xx+41,yy+15,hot?0xee197fb5:0xed101827);
   g.method_25300(font,j==10?"Stop":labels[j],xx,yy-4,-1);
  }m.popMatrix();
 }
 public boolean method_25402(class_11909 e,boolean dbl){
  if(hover>=0){choice=hover==10?-1:hover;start=System.nanoTime();method_25419();}
  return true;
 }
 static float age(class_10055 a){
  var me=class_310.method_1551().field_1724;
  if(choice<0||me==null||a.field_53528!=me.method_5628())return -1;
  float t=(float)((System.nanoTime()-start)*1e-9);
  return t>(choice==2?1.2f:6f)?-1:t;
 }
 public static void pose(class_591 model,class_10055 state){
  float t=age(state);if(t<0)return;
  var r=model.field_3401;var l=model.field_27433;
  float k=Math.min(1,Math.min(t,6-t)*6),s=Vanity.sin(t*7);
  switch(choice){
   case 0:r.field_3674=k*(2+s);l.field_3674=k*(-2+s);model.field_3392.field_3654=s*.72f;model.field_3397.field_3654=-s*.72f;break;
   case 1:r.field_3674=k*(2.5f+s*.4f);break;
   case 3:r.field_3654=-1.52f*k;r.field_3675=-.83f*k;l.field_3674=-2.2f*k;model.field_3398.field_3654=.53f*k;break;
   case 4:model.field_3392.field_3654=model.field_3397.field_3654=-1.55f*k;break;
   case 6:r.field_3654=l.field_3654=-1.5f+.45f*s;break;
   case 7:r.field_3654=l.field_3654=-1.52f*k;r.field_3675=(-.52f+.28f*s)*k;l.field_3675=-r.field_3675;break;
   case 8:r.field_3654=-2.25f*k;r.field_3675=-.6f*k;model.field_3398.field_3654=.35f*k;break;
   case 9:r.field_3654=-1.57f*k;r.field_3674=t*7;break;
  }
 }
 public static void body(class_10055 a,class_4587 m){
  float t=age(a);if(t<0)return;
  float k=Math.min(1,Math.min(t,6-t)*6);
  if(choice==4)m.method_46416(0,-.66f*k,0);
  if(choice==2||choice==5||choice==6){
   float angle=choice==2?t/1.2f*6.283185f:choice==5?1.57f*k:-1.57f*k;
   float y=choice==2?.95f+.64f*Vanity.sin(t/1.2f*3.14159f):.95f-k*(choice==5?.67f:.55f+.11f*Vanity.sin(t*7));
   m.method_46416(0,y,0);m.method_22907(new org.joml.Quaternionf().rotationX(angle));m.method_46416(0,-.95f,0);
  }
 }
}
