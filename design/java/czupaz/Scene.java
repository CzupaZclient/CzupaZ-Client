package czupaz;
import net.minecraft.*;
import java.util.function.Supplier;
public final class Scene extends Frost {
 final class_310 mc=class_310.method_1551();
 final class_442 parent;
 final class_2960[] art=new class_2960[5];
 class_332 ui;
 float scale=1;
 Supplier<class_8685> lookup;
 class_8765 model;
 String owner="";
 public Scene(class_442 p){
  parent=p; version="1.21.11  |  Fabric";hasPacks=true;
  String[] names={"frost","winter","sky","edge","prints"};
  for(int j=0;j<5;j++)art[j]=class_2960.method_60655("czupazhud","textures/"+names[j]+".png");
  try{Class.forName("ru.vidtu.ias.screen.AccountScreen",false,Scene.class.getClassLoader());accounts=true;}catch(Exception|LinkageError ignored){}
 }
 public void render(class_332 ctx,int x,int y){
  ui=ctx; player=mc.method_1548().method_1676();allowed=mc.method_29043();
  if(!owner.equals(player)||lookup==null){
   owner=player;model=null;fitting=null;
   lookup=mc.method_1582().method_73544(mc.method_53462(),false);
   // PRIMARY-ONLY
   Badges.readSkin(mc);
   Supplier<class_8685> base=lookup;
   lookup=()->Badges.menuSkin(base.get());
   // PRIMARY-END
  }
  int w=ctx.method_51421(),h=ctx.method_51443();
  scale=Math.max(.001f,Math.min(w/1040f,h/1080f));
  var stack=ctx.method_51448();stack.pushMatrix();stack.scale(scale);
  try{frame(Math.round(w/scale),Math.round(h/scale),(int)(x/scale),(int)(y/scale));}finally{stack.popMatrix();}
  if(page==4){
   int a=Math.max(32,(int)(184*scale)),b=Math.max(55,(int)(295*scale));
   if(model==null||model.method_25368()!=a||model.method_25364()!=b)model=new class_8765(a,b,mc.method_31974(),lookup);
   model.method_48229((w-a)/2,h/2-(int)(60*scale));model.method_25394(ctx,x,y,0f);
  }
 }
 public void hit(double x,double y,int button){click((int)(x/scale),(int)(y/scale),button);}
 // MODEL-BEGIN
 class_8765 fitting;
 boolean nativeSkin(int x,int y,float z,float angle){
  int w=Math.max(24,Math.round(39*z*scale)),h=Math.max(32,Math.round(35*z*scale));
  if(fitting==null||fitting.method_25368()!=w||fitting.method_25364()!=h)fitting=new class_8765(w,h,mc.method_31974(),lookup);
  czupaz.mixin.Spin accessor=(czupaz.mixin.Spin)(Object)fitting;
  Dressing.prepare(fitting,closet.outfit());
  accessor.czX(-4f);accessor.czY((float)Math.toDegrees(angle));
  fitting.method_48229(Math.round(x*scale)-w/2,Math.round((y+8*z)*scale)-h/2);
  var ctx=ui;var stack=ctx.method_51448();stack.popMatrix();
  try{fitting.method_25394(ctx,0,0,0f);}finally{stack.pushMatrix();stack.scale(scale);}
  return true;
 }
 // MODEL-END
 // PRIMARY-ONLY-EXTRA
 boolean autoSync(){return Cloud.automatic(mc);}
 void cloud(int n){Cloud.action(mc,n);} String cloudStatus(){return Cloud.status();}
 boolean fabricPreview(int index,int shade,int x,int y,int w,int h){
  var token=Live.texture(index,shade,art[0]);if(token==art[0])return false;
  ui.method_25293(class_10799.field_56883,token,x-w/2,y,1f,0f,w,h,10,16,32,16,0xffffffff);return true;
 }
 int lastKey;
 public void tick(){
  super.tick();Cloud.menu(mc);
  if(page!=6||!closet.typing)return;
  long handle=mc.method_22683().method_4490();
  int key=0;
  for(int j=0;j<36;j++)if(org.lwjgl.glfw.GLFW.glfwGetKey(handle,Closet.keys.charAt(j))==1)key=50+j;
  if(org.lwjgl.glfw.GLFW.glfwGetKey(handle,259)==1)key=86;
  if(org.lwjgl.glfw.GLFW.glfwGetKey(handle,257)==1)key=42;
  if(key!=0&&key!=lastKey)closet.click(this,key);
  lastKey=key;
 }
 boolean primary(){return true;}
 void reload(){tell(Live.load()?"PNG • wybierz ostatnią pelerynę":"Wgraj PNG do config/czupaz/cape");}
 // EXTRA-END
 void face(int x,int y,int w,int h,int u,int v,int sw,int sh){
  ui.method_25293(class_10799.field_56883,lookup.get().comp_1626().comp_3627(),x,y,(float)u,(float)v,w,h,sw,sh,64,64,0xffffffff);
 }
 protected void draw(int i,int x,int y,int w,int h,int u,int v,int sw,int sh,int a){
  if(i==0||i==4)ui.method_25293(class_10799.field_56883,art[i],x,y,(float)u,(float)v,w,h,sw,sh,2048,2048,(a<<24)|0xffffff);
  else ui.method_25290(class_10799.field_56883,art[i],x,y,0f,0f,w,h,w,h);
 }
 protected void rect(int x,int y,int w,int h,int c){ui.method_25294(x,y,x+w,y+h,c);}
 protected void dot(int x,int y,int s,int col){ui.method_25294(x,y,x+s,y+s,col);}
 protected void head(int x,int y,int s){class_7532.method_52722(ui,lookup.get(),x,y,s);}
 protected void skin(int x,int y,int w,int h){}
 protected void link(String url){class_156.method_668().method_670(url);}
 public static void record(){
  class_310 client=class_310.method_1551();
  if(client.field_1724==null||client.field_1687==null)return;
  Dance.tick(client);
  var me=client.field_1724;var delta=me.method_18798();Vanity.move(delta.field_1352,delta.field_1351,delta.field_1350,me.method_36454(),me.method_24828());
  class_642 entry=client.method_1558();
  if(entry!=null)joined(entry.field_3752,entry.field_3761);
 }
 protected void action(int n){
  switch(n){
   case 0:mc.method_1507(new class_526(parent));break;
   case 1:mc.method_1507(new class_500(parent));break;
   case 2:class_412.method_36877(parent,mc,class_639.method_2950(target()),new class_642(server(),target(),class_642.class_8678.field_45611),false,null);break;
   case 4:mc.method_1507(new class_429(parent,mc.field_1690));break;
   case 5:mc.method_1592();break;
   case 6:mc.method_1507(new class_4325(parent));break;
   case 8:mc.method_1507(new class_426(parent,mc.field_1690,mc.method_1526()));break;
   case 10:mc.method_1507(new class_4189(parent,mc.field_1690));break;
   case 13:Modern.settings();break;
   case 19:Packs.open();break;
   case 20:try{mc.method_1507((class_437)Class.forName("ru.vidtu.ias.screen.AccountScreen").getConstructor(class_437.class).newInstance(parent));}catch(Exception e){tell("IAS: "+e.getClass().getSimpleName());}break;
  }
 }
}
