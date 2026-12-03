package net.almer.control_swap.mixin;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyMapping.class)
public interface KeyMappingMixin {
    @Accessor("clickCount")
    int controlSwap$getClickCount();
    @Accessor("clickCount")
    void controlSwap$setClickCount(int value);
}
