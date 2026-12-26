package czupaz.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(value=class_922.class,remap=false)
abstract class OutfitHook {
 @Shadow(remap=false) protected abstract boolean method_4046(class_3887 feature);
 @Inject(method="<init>",at=@At("RETURN"),remap=false)
 private void czOutfit(CallbackInfo ci){
  if((Object)this instanceof class_1007 avatar)method_4046(new czupaz.Wear(avatar));
 }
}
