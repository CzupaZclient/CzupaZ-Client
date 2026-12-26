package czupaz.mixin;

import czupaz.Modern;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(
    value = {class_638.class, class_853.class},
    remap = false)
abstract class FlatFaces {
  @Inject(method = "method_24852", at = @At("HEAD"), cancellable = true, remap = false)
  private void czFace(CallbackInfoReturnable<Float> c) {
    if (Modern.flat()) c.setReturnValue(1f);
  }
}

@Mixin(value = class_310.class, remap = false)
abstract class FlatCorners {
  @Inject(method = "method_1588", at = @At("HEAD"), cancellable = true, remap = false)
  private static void czAo(CallbackInfoReturnable<Boolean> c) {
    if (Modern.flat() || Modern.fast(105)) c.setReturnValue(false);
  }
}

@Mixin(value = class_765.class, remap = false)
abstract class LightPass {
  @ModifyArg(
      method = "method_3313",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;",
              ordinal = 0),
      index = 0,
      remap = false)
  private float czAmbient(float original) {
    return Modern.flat() ? 1 : original;
  }

  @ModifyArg(
      method = "method_3313",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lcom/mojang/blaze3d/buffers/Std140Builder;putVec3(Lorg/joml/Vector3fc;)Lcom/mojang/blaze3d/buffers/Std140Builder;",
              ordinal = 1),
      index = 0,
      remap = false)
  private org.joml.Vector3fc czWhite(org.joml.Vector3fc original) {
    return Modern.flat() ? new org.joml.Vector3f(1.1f) : original;
  }
}

@Mixin(value = class_761.class, remap = false)
abstract class FastSky {
  @Inject(method = "method_62204", at = @At("HEAD"), cancellable = true, remap = false)
  private void czClouds(CallbackInfo c) {
    if (Modern.fast(102)) c.cancel();
  }

  @Inject(method = "method_62203", at = @At("HEAD"), cancellable = true, remap = false)
  private void czWeather(CallbackInfo c) {
    if (Modern.fast(103)) c.cancel();
  }

  @Inject(method = "method_62200", at = @At("HEAD"), cancellable = true, remap = false)
  private void czSkyLayer(CallbackInfo c) {
    if (Modern.fast(110)) c.cancel();
  }
}

@Mixin(value = class_897.class, remap = false)
abstract class FastEntity {
  @Inject(
      method = "method_72979",
      at = @At(value = "INVOKE", target = "Ljava/util/List;clear()V", shift = At.Shift.AFTER),
      cancellable = true,
      remap = false)
  private void czShadow(CallbackInfo c) {
    if (Modern.flat() || Modern.fast(104)) c.cancel();
  }

  @Inject(method = "method_3933", at = @At("HEAD"), cancellable = true, remap = false)
  private void czCull(
      class_1297 e,
      class_4604 view,
      double x,
      double y,
      double z,
      CallbackInfoReturnable<Boolean> c) {
    if (Modern.fast(107) && e instanceof class_1542) {
      int r = Modern.range(107);
      if (e.method_5649(x, y, z) > r * r) c.setReturnValue(false);
    }
  }
}

@Mixin(value = class_702.class, remap = false)
abstract class FastParticles {
  @Unique private int czCounter;

  @Inject(method = "method_3056", at = @At("HEAD"), cancellable = true, remap = false)
  private void czParticles(
      class_2394 effect,
      double x,
      double y,
      double z,
      double vx,
      double vy,
      double vz,
      CallbackInfoReturnable<class_703> c) {
    if (Modern.fast(108)) {
      var camera = class_310.method_1551().method_1560();
      int r = Modern.range(108);
      if (camera != null && camera.method_5649(x, y, z) > r * r) {
        c.setReturnValue(null);
        return;
      }
    }
    if (Modern.fast(106) && ++czCounter % Modern.stride() != 0) c.setReturnValue(null);
  }
}

@Mixin(value = class_757.class, remap = false)
abstract class FastBlur {
  @Inject(method = "method_57796", at = @At("HEAD"), cancellable = true, remap = false)
  private void czBlur(CallbackInfo c) {
    if (Modern.fast(109)) c.cancel();
  }
}

@Mixin(value = class_329.class, remap = false)
abstract class FastEdges {
  @Inject(method = "method_1735", at = @At("HEAD"), cancellable = true, remap = false)
  private void czVignette(CallbackInfo c) {
    if (Modern.fast(111)) c.cancel();
  }
}
