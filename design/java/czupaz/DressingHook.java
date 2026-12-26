package czupaz.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.*;
@Mixin(value=class_11238.class,remap=false)
abstract class DressingHook extends class_11239<class_11255> {
 protected DressingHook(class_4597.class_4598 q){super(q);}
 @Inject(method="method_70912",at=@At(value="INVOKE",target="Lnet/minecraft/class_4587;method_46416(FFF)V",shift=At.Shift.AFTER),remap=false)
 private void czRoom(class_11255 state,class_4587 pose,CallbackInfo ci){
  if(czupaz.Dressing.matches(state.comp_4141())){pose.method_46416(0,.19f,0);pose.method_22905(.81f,.81f,.81f);}
 }
 @Inject(method="method_70912",at=@At(value="INVOKE",target="Lnet/minecraft/class_4597$class_4598;method_22993()V"),remap=false)
 private void czFit(class_11255 state,class_4587 pose,CallbackInfo ci){
  czupaz.Dressing.render(state.comp_4141(),pose,field_59933);
 }
}
