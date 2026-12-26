package czupaz.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(value=class_591.class,remap=false)
abstract class GestureHook {
 @Inject(method="method_62110",at=@At("RETURN"),remap=false)
 private void czGesture(class_10055 s,CallbackInfo ci){czupaz.Dance.pose((class_591)(Object)this,s);}
}
@Mixin(value=class_1007.class,remap=false)
abstract class MotionHook {
 @Inject(method="method_4212",at=@At("RETURN"),remap=false)
 private void czMotion(class_10055 s,class_4587 m,float a,float b,CallbackInfo ci){czupaz.Dance.body(s,m);}
}
