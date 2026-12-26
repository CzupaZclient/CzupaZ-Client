package czupaz.mixin;
import czupaz.Vanity;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=class_972.class,remap=false)
abstract class CapeHook {
 @Inject(method="method_4177",at=@At("HEAD"),cancellable=true,remap=false)
 private void czOnlyOneCape(class_4587 m,class_11659 q,int light,class_10055 a,float yaw,float pitch,CallbackInfo ci){
  var mc=class_310.method_1551();
  if(mc.field_1724==null||mc.field_1687==null)return;
  String outfit=null;
  if(a.field_53528==mc.field_1724.method_5628())outfit=mc.method_1548().method_1676();
  else if(!czupaz.Badges.hidden()){
   var peer=mc.field_1687.method_8469(a.field_53528);
   if(peer instanceof class_742)outfit=czupaz.Badges.outfit(peer.method_5667());
  }
  if(Vanity.replacesCape(outfit))ci.cancel();
 }
}
