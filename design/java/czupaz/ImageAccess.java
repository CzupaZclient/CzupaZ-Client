package czupaz.mixin;

@org.spongepowered.asm.mixin.Mixin(value = net.minecraft.class_1011.class, remap = false)
public interface ImageAccess {
  @org.spongepowered.asm.mixin.gen.Accessor(value = "field_4988", remap = false)
  long czPointer();
}
