package czupaz.mixin;

import czupaz.Modern;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_437.class, remap = false)
abstract class WallHook {
  @org.spongepowered.asm.mixin.Shadow(remap = false)
  protected abstract <T extends class_364 & class_4068 & class_6379> T method_37063(T widget);

  @Inject(method = "method_25423", at = @At("TAIL"), remap = false)
  private void czShortcut(int w, int h, CallbackInfo ci) {
    if ((Object) this instanceof class_433)
      method_37063(
          class_4185
              .method_46430(class_2561.method_43470("Paczki"), btn -> czupaz.Packs.open())
              .method_46434(w - 166, 7, 74, 20)
              .method_46431());
    if ((Object) this instanceof class_433)
      method_37063(
          class_4185
              .method_46430(class_2561.method_43470("CzupaZ"), btn -> Modern.settings())
              .method_46434(w - 86, 7, 78, 20)
              .method_46431());
  }

}

@Mixin(value = class_4264.class, remap = false)
abstract class ButtonHook {
  @Inject(method = "method_75794", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
  private void czBtn(class_332 ctx, CallbackInfo ci) {
    if (!(class_310.method_1551().field_1755 instanceof class_433)) return;
    class_4264 item = (class_4264) (Object) this;
    int x = item.method_46426(),
        y = item.method_46427(),
        w = item.method_25368(),
        h = item.method_25364();
    if (w < 60) return;
    int color = item.method_25367() ? 0xeb6d45cb : 0xe1181a1f;
    ctx.method_25294(x + 2, y, x + w - 2, y + h, color);
    ctx.method_25294(x, y + 2, x + 2, y + h - 2, color);
    ctx.method_25294(x + w - 2, y + 2, x + w, y + h - 2, color);
    ci.cancel();
  }
}

@Mixin(value = class_425.class, remap = false)
abstract class LoadingHook {
  @org.spongepowered.asm.mixin.Shadow(remap = false)
  private float field_17770;

  @org.spongepowered.asm.mixin.Shadow(remap = false)
  private long field_17771;

  @Inject(method = "method_25394", at = @At("TAIL"), remap = false, require = 0)
  private void czLoad(class_332 ctx, int mx, int my, float dt, CallbackInfo ci) {
    if (field_17771 >= 0) return;
    int w = ctx.method_51421(), h = ctx.method_51443(), W = Math.max(w, h * 16 / 9), H = W * 9 / 16;
    ctx.method_71048();
    ctx.method_25290(
        class_10799.field_56883,
        class_2960.method_60655("czupazhud", "textures/winter.png"),
        (w - W) / 2,
        (h - H) / 2,
        0f,
        0f,
        W,
        H,
        W,
        H);
    ctx.method_25294(0, 0, w, h, 0x99061121);
    ctx.method_25290(
        class_10799.field_56883,
        class_2960.method_60655("czupazhud", "textures/mono.png"),
        w / 2 - 16,
        h / 2 - 24,
        0f,
        0f,
        32,
        32,
        32,
        32);
    ctx.method_25294(w / 2 - 45, h / 2 + 17, w / 2 + 45, h / 2 + 20, 0x55ffffff);
    ctx.method_25294(
        w / 2 - 45, h / 2 + 17, w / 2 - 45 + (int) (90 * field_17770), h / 2 + 20, 0xffffffff);
  }
}

@Mixin(value = class_310.class, remap = false)
abstract class TickHook {
  @Inject(method = "method_1574", at = @At("HEAD"), remap = false)
  private void czTick(CallbackInfo ci) {
    if (Modern.self != null) Modern.self.camera();
  }
}

@Mixin(value = class_329.class, remap = false)
abstract class AimHook {
  @Redirect(
      method = "method_1736",
      at =
          @At(
              value = "INVOKE",
              ordinal = 0,
              target =
                  "Lnet/minecraft/class_332;method_52706(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIII)V"),
      remap = false,
      require = 0)
  private void czAim(
      class_332 ctx,
      com.mojang.blaze3d.pipeline.RenderPipeline pipeline,
      class_2960 id,
      int x,
      int y,
      int w,
      int h) {
    if (Modern.self == null || !Modern.self.aim(ctx)) ctx.method_52706(pipeline, id, x, y, w, h);
  }
}

@Mixin(value = class_757.class, remap = false)
abstract class ZoomHook {
  @org.spongepowered.asm.mixin.Unique private org.joml.Matrix4f czhurtPosition;
  @org.spongepowered.asm.mixin.Unique private org.joml.Matrix3f czhurtNormal;
  @Inject(method="method_3198",at=@At("HEAD"),cancellable=true,remap=false)
  private void czhurtStart(class_4587 stack,float delta,CallbackInfo ci){
    if(Modern.hurtStrength==0){ci.cancel();return;}
    if(Modern.hurtStrength==1)return;
    if(czhurtPosition==null){czhurtPosition=new org.joml.Matrix4f();czhurtNormal=new org.joml.Matrix3f();}
    var entry=stack.method_23760();
    czhurtPosition.set(entry.method_23761());
    czhurtNormal.set(entry.method_23762());
  }
  @Inject(method="method_3198",at=@At("RETURN"),remap=false)
  private void czhurtEnd(class_4587 stack,float delta,CallbackInfo ci){
    float factor=Modern.hurtStrength;
    if(factor<=0||factor>=1||czhurtPosition==null)return;
    var entry=stack.method_23760();
    entry.method_23761().lerp(czhurtPosition,1-factor);
    entry.method_23762().lerp(czhurtNormal,1-factor);
  }

  @org.spongepowered.asm.mixin.Unique private org.joml.Matrix4f czwalkPosition;
  @org.spongepowered.asm.mixin.Unique private org.joml.Matrix3f czwalkNormal;
  @Inject(method="method_3186",at=@At("HEAD"),cancellable=true,remap=false)
  private void czwalkStart(class_4587 stack,float delta,CallbackInfo ci){
    if(Modern.walkStrength==0){ci.cancel();return;}
    if(Modern.walkStrength==1)return;
    if(czwalkPosition==null){czwalkPosition=new org.joml.Matrix4f();czwalkNormal=new org.joml.Matrix3f();}
    var entry=stack.method_23760();
    czwalkPosition.set(entry.method_23761());
    czwalkNormal.set(entry.method_23762());
  }
  @Inject(method="method_3186",at=@At("RETURN"),remap=false)
  private void czwalkEnd(class_4587 stack,float delta,CallbackInfo ci){
    float factor=Modern.walkStrength;
    if(factor<=0||factor>=1||czwalkPosition==null)return;
    var entry=stack.method_23760();
    entry.method_23761().lerp(czwalkPosition,1-factor);
    entry.method_23762().lerp(czwalkNormal,1-factor);
  }

  @Inject(method = "method_3196", at = @At("RETURN"), cancellable = true, remap = false)
  private void czZoom(
      org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Float> ci) {
    if (Modern.self != null) ci.setReturnValue(Modern.lens(ci.getReturnValue()));
  }
}

@Mixin(value = class_1297.class, remap = false)
abstract class LookHook {
  @Inject(method = "method_5872", at = @At("HEAD"), cancellable = true, remap = false)
  private void czTurn(double x, double y, CallbackInfo ci) {
    if (Modern.free && (Object) this == class_310.method_1551().field_1724) {
      Modern.angle += (float) (x * Modern.factor());
      Modern.tilt = Math.max(-89f, Math.min(89f, Modern.tilt + (float) (y * Modern.factor())));
      ci.cancel();
    }
  }
}

@Mixin(value = class_4184.class, remap = false)
abstract class RotationHook {
  @ModifyVariable(
      method = "method_19325",
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0,
      remap = false)
  private float czYaw(float v) {
    return Modern.free ? Modern.rotation() : v;
  }

  @ModifyVariable(
      method = "method_19325",
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 1,
      remap = false)
  private float czPitch(float v) {
    return Modern.free ? Modern.tilt : v;
  }
}

@Mixin(value = class_1799.class, remap = false)
abstract class FoilHook {
  @Inject(method = "method_7958", at = @At("RETURN"), cancellable = true, remap = false)
  private void czFoil(
      org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> ci) {
    boolean before = ci.getReturnValueZ(), after = Modern.foil(this, before);
    if (before != after) ci.setReturnValue(after);
  }
}

@Mixin(value = class_759.class, remap = false)
abstract class HandHook {
  @ModifyVariable(
      method = "method_3228",
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0,
      remap = false)
  private int czLight(int light) {
    return Modern.light(light);
  }

  @Inject(method = "method_3228", at = @At("HEAD"), remap = false)
  private void czBefore(
      class_742 p,
      float dt,
      float pitch,
      class_1268 hand,
      float swing,
      class_1799 item,
      float equip,
      class_4587 stack,
      class_11659 queue,
      int light,
      CallbackInfo ci) {
    stack.method_22903();
    Modern.position(stack, hand, p);
  }

  @Inject(method = "method_3228", at = @At("RETURN"), remap = false)
  private void czAfter(
      class_742 p,
      float dt,
      float pitch,
      class_1268 hand,
      float swing,
      class_1799 item,
      float equip,
      class_4587 stack,
      class_11659 queue,
      int light,
      CallbackInfo ci) {
    stack.method_22909();
  }
}

@Mixin(value = class_312.class, remap = false)
abstract class WheelHook {
  @Inject(method = "method_1598", at = @At("HEAD"), cancellable = true, remap = false)
  private void czWheel(long window, double horizontal, double vertical, CallbackInfo ci) {
    if (Modern.self != null && Modern.self.wheel(window, vertical)) ci.cancel();
  }
}

@Mixin(value = class_765.class, remap = false)
abstract class BrightnessHook {
  @ModifyArg(
      method = "method_3313",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;",
              ordinal = 3),
      index = 0,
      remap = false)
  private float czLightBoost(float original) {
    return Modern.self == null ? original : Modern.self.lightBoost(original);
  }
}

@Mixin(value = class_4603.class, remap = false)
abstract class FireHook {
  @ModifyArg(
      method = "method_23070",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_4587;method_46416(FFF)V"),
      index = 1,
      remap = false)
  private static float czLowerFire(float original) {
    return Modern.self == null ? original : Modern.self.lowerFire(original);
  }
}

@Mixin(value = class_1007.class, remap = false)
abstract class BadgeHook {
  @Inject(method = "method_62604", at = @At("TAIL"), remap = false)
  private void czBadge(class_11890 player, class_10055 state, float partial, CallbackInfo ci) {
    if (player instanceof class_742)
      state.field_53337 = czupaz.Badges.label(player.method_5667(), state.field_53337);
  }
}

@Mixin(value = class_1007.class, remap = false)
abstract class SelfHook {
  @Inject(method = "method_74935", at = @At("RETURN"), cancellable = true, remap = false)
  private void czSelf(
      class_11890 player,
      double distance,
      org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> ci) {
    if (player == class_310.method_1551().field_1724
        && class_310.method_1498()
        && !player.method_5767()
        && !player.method_7325()) ci.setReturnValue(true);
  }
}

@Mixin(value = class_355.class, remap = false)
abstract class TabHook {
  @Inject(method = "method_1918", at = @At("RETURN"), cancellable = true, remap = false)
  private void czTab(
      class_640 info,
      org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<class_2561> ci) {
    ci.setReturnValue(czupaz.Badges.label(info.method_2966().id(), ci.getReturnValue()));
  }
}

@Mixin(value = class_329.class, remap = false)
abstract class SoloHook {
  @Redirect(
      method = "method_55804",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_310;method_1542()Z"),
      require = 0,
      remap = false)
  private boolean czTabInSolo(class_310 mc) {
    return false;
  }
}

@Mixin(value = class_640.class, remap = false)
abstract class LocalSkinHook {
  @Inject(method = "method_52810", at = @At("RETURN"), cancellable = true, remap = false)
  private void czLocal(
      org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<class_8685> ci) {
    ci.setReturnValue(
        czupaz.Badges.skin(((class_640) (Object) this).method_2966().id(), ci.getReturnValue()));
  }
}

@Mixin(value = class_465.class, remap = false)
abstract class BoxHook {
  @org.spongepowered.asm.mixin.Shadow(remap = false)
  protected class_1735 field_2787;

  @Inject(method = "method_2380", at = @At("HEAD"), cancellable = true, remap = false)
  private void czBox(class_332 c, int x, int y, CallbackInfo ci) {
    if (Modern.self != null
        && field_2787 != null
        && Modern.self.shulker(c, field_2787.method_7677(), x, y)) ci.cancel();
  }
}

@Mixin(value = class_340.class, remap = false)
abstract class DebugHook {
  @Inject(method = "method_1846", at = @At("HEAD"), cancellable = true, remap = false)
  private void czDebug(class_332 c, CallbackInfo ci) {
    if (Modern.self != null && Modern.self.debugPanel(c)) ci.cancel();
  }
}
