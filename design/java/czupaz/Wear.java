package czupaz;
import net.minecraft.*;
import java.util.*;
import org.joml.Quaternionf;
public final class Wear extends class_3887 {
 final class_630 cube=new class_630(List.of(new class_630.class_628(0,0,-.5f,-.5f,-.5f,1,1,1,0,0,0,false,16,16,EnumSet.allOf(class_2350.class))),Map.of());
 final class_2960 cloth=class_2960.method_60655("czupazhud","textures/cloth.png");
 final class_630[] bands=new class_630[16];
 final class_2960[] art=new class_2960[40];
 public Wear(class_1007 r){super(r);
 for(int j=0;j<16;j++)bands[j]=new class_630(List.of(new class_630.class_628(0,j-1,-5,-.5f,-.5f,10,1,1,0,0,0,false,32,16,EnumSet.allOf(class_2350.class))),Map.of());
 for(int j=0;j<40;j++)art[j]=class_2960.method_60655("czupazhud","textures/silk"+j+".png");}
 @Override public void method_4199(class_4587 m,class_11659 q,int light,class_10017 state,float yaw,float pitch){
  var mc=class_310.method_1551();var me=mc.field_1724;
  if(me==null||!(state instanceof class_10055 a)||a.field_53333||mc.field_1687==null)return;
  var layer=class_12249.method_75982(cloth);
  boolean local=a.field_53528==me.method_5628();
  if(!local&&Frost.on("hidePeers"))return;
  var entity=local?me:mc.field_1687.method_8469(a.field_53528);
  if(!(entity instanceof class_742 player)||player.method_7325())return;
  UUID id=player.method_5667();
  String p=local?mc.method_1548().method_1676():Badges.outfit(id);
  if(p==null)return;
  Silk silk=local?Vanity.silk:Badges.cloth.computeIfAbsent(id,key->new Silk());
  silk.gliding=player.method_6128();
  if(!local&&silk.sample!=player.field_6012){
   silk.sample=player.field_6012;var delta=player.method_18798();
   silk.input((float)Math.hypot(delta.field_1352,delta.field_1350),(float)delta.field_1351,player.method_36454(),player.method_24828());
  }
  int index=Vanity.pick(p,0);
  var fabric=index<0?layer:class_12249.method_76000(local?Live.texture(index,Vanity.color(p,index),art[index]):art[index]);
  Vanity.renderWith(silk,p,a.field_53334,yaw,pitch,player.method_5624(),new Vanity.Pose(){
   public void start(float x,float y,float z,float rx,float ry){
    m.method_22903();m.method_46416(x/16,y/16,z/16);m.method_22907(new Quaternionf().rotationYXZ(ry,rx,0));
   }
   public void end(){m.method_22909();}
  },(x,y,z,w,h,d,c)->{
   m.method_22903();m.method_46416(x/16,y/16,z/16);boolean band=c<0;var part=band?bands[-c-1]:cube;var mat=band?fabric:layer;
   if(band){m.method_22905(1,h,d);c=!local&&p.charAt(2)!=65?Vanity.color(p,index):0xffffff;}
   else m.method_22905(w,h,d);
   q.method_73492(part,m,mat,band&&Frost.on("shine")?15728880:light,655360,null,c|0xff000000,null);
   m.method_22909();
  });
 }
}
