package czupaz.mixin;
import net.minecraft.*;
import czupaz.Scene;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(value=class_442.class,remap=false,priority=1500)
abstract class HomeHook {
 @Unique private Scene czHome;
 @Inject(method="method_25394",at=@At("HEAD"),cancellable=true,remap=false)
 private void czDraw(class_332 c,int x,int y,float f,CallbackInfo ci){
  if(class_310.method_1551().method_1530())return;
  if(czHome==null)czHome=new Scene((class_442)(Object)this);
  czHome.render(c,x,y);ci.cancel();
 }
 @Inject(method="method_25402",at=@At("HEAD"),cancellable=true,remap=false)
 private void czClick(class_11909 e,boolean dbl,CallbackInfoReturnable<Boolean> ci){
  if(czHome!=null){czHome.hit(e.comp_4798(),e.comp_4799(),e.method_74245());ci.setReturnValue(true);}
 }
 @Inject(method="method_25393",at=@At("HEAD"),remap=false)
 private void czUpdate(CallbackInfo ci){if(czHome!=null)czHome.tick();}
}
@Mixin(value=class_310.class,remap=false)
abstract class HistoryHook{
 @Inject(method="method_1574",at=@At("TAIL"),remap=false)
 private void czRecord(CallbackInfo ci){Scene.record();}
}
@Pseudo
@Mixin(targets="ru.vidtu.ias.IASMinecraft",remap=false)
abstract class AccountCaption {
 @Inject(method="onDraw",at=@At("HEAD"),cancellable=true,require=0,remap=false)
 private static void czCaption(class_437 screen,class_327 font,class_332 graphics,CallbackInfo ci){
  if(screen instanceof class_442&&!class_310.method_1551().method_1530())ci.cancel();
 }
}
