package czupaz.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(value=net.minecraft.class_8765.class,remap=false)
public interface Spin {
 @Accessor(value="field_59834",remap=false) net.minecraft.class_591 czWide();
 @Accessor(value="field_59835",remap=false) net.minecraft.class_591 czSlim();
 @Accessor(value="field_46005",remap=false) void czX(float angle);
 @Accessor(value="field_46006",remap=false) void czY(float angle);
}
