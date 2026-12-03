package dev.jensh.dtcregistryfix.mixin;

import net.Gabou.dynamictreescompat.detection.StructuralRegistryDetector;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Other mods build leaf variants from DTC's own generated leaves (for example Every Compat's
 * {@code everycomp:ch/dynamictreescompat/...}). Accepting those as foliage feeds each generated
 * pack into the next detection, so the pack never settles and clients resync on every restart.
 */
@Mixin(value = StructuralRegistryDetector.class, remap = false)
public abstract class StructuralRegistryDetectorMixin {
    @Inject(method = "isLeavesLike", at = @At("HEAD"), cancellable = true, require = 1)
    private void dtcRegistryFix$ignoreDerivedLeaves(Block block, ResourceLocation blockId, CallbackInfoReturnable<Boolean> callback) {
        String path = blockId.getPath();
        if (path.startsWith("dynamictreescompat/") || path.contains("/dynamictreescompat/")) {
            callback.setReturnValue(false);
        }
    }
}
