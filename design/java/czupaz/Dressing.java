package czupaz;
import net.minecraft.*;
import java.util.*;
import org.joml.Quaternionf;
public final class Dressing {
 static final Dressing instance=new Dressing();
 static final Silk simulation=new Silk();
 static {simulation.preview=true;}
 static volatile Dressing.Frame current;
 record Frame(Object wide,Object slim,String outfit,class_2960 cape){}
 static void prepare(Object widget,String p){
  var spin=(czupaz.mixin.Spin)widget;
  int i=Vanity.pick(p,0);
  current=new Frame(spin.czWide(),spin.czSlim(),p,i<0?null:Live.texture(i,Vanity.color(p,i),instance.art[i]));
 }
 public static boolean matches(Object model){
  var frame=current;
  return frame!=null&&(model==frame.wide||model==frame.slim);
 }
 public static void render(Object model,class_4587 m,class_4597.class_4598 q){
  var frame=current;
  if(frame==null||model!=frame.wide&&model!=frame.slim)return;
  instance.paint(frame.outfit,frame.cape,m,q);
 }
 final class_630 cube=new class_630(List.of(new class_630.class_628(0,0,-.5f,-.5f,-.5f,1,1,1,0,0,0,false,16,16,EnumSet.allOf(class_2350.class))),Map.of());
 final class_2960 cloth=class_2960.method_60655("czupazhud","textures/cloth.png");
 final class_630[] bands=new class_630[16];
 final class_2960[] art=new class_2960[40];
 private Dressing(){
 for(int j=0;j<16;j++)bands[j]=new class_630(List.of(new class_630.class_628(0,j-1,-5,-.5f,-.5f,10,1,1,0,0,0,false,32,16,EnumSet.allOf(class_2350.class))),Map.of());
 for(int j=0;j<40;j++)art[j]=class_2960.method_60655("czupazhud","textures/silk"+j+".png");}

 private void paint(String p,class_2960 cape,class_4587 m,class_4597.class_4598 q){
  int light=15728880,index=Vanity.pick(p,0);
  var layer=class_12249.method_75982(cloth);
  var fabric=index<0?layer:class_12249.method_76000(cape==null?art[index]:cape);
  Vanity.renderWith(simulation,p,false,0,0,false,new Vanity.Pose(){
   public void start(float x,float y,float z,float rx,float ry){
    m.method_22903();m.method_46416(x/16,y/16,z/16);m.method_22907(new Quaternionf().rotationYXZ(ry,rx,0));
   }
   public void end(){m.method_22909();}
  },(x,y,z,w,h,d,c)->{
   m.method_22903();m.method_46416(x/16,y/16,z/16);boolean band=c<0;var part=band?bands[-c-1]:cube;var mat=band?fabric:layer;
   if(band){m.method_22905(1,h,d);c=0xffffff;}
   else m.method_22905(w,h,d);
   part.method_22699(m,q.method_73477(mat),light,655360,c|0xff000000);
   m.method_22909();
  });
 }
}
