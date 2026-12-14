package dev.jensh.dtcregistryfix.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * DTC notes the biome at the origin of every placed feature before it runs. World generation only
 * has the chunks around the one being decorated, and data packs with wide random patches place
 * features further out than that. Vanilla skips such a placement with a log line; DTC's biome
 * lookup throws instead and the whole chunk fails to generate. The trace only uses the biome for
 * its report, so an origin outside the region simply gets no biome.
 */
@Mixin(targets = "net.Gabou.dynamictreescompat.worldgen.WorldGenTreeTrace$TraceExecution", remap = false)
public abstract class TraceExecutionMixin {
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/WorldGenLevel;getBiome(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/Holder;"),
        require = 1)
    private Holder<Biome> dtcRegistryFix$biomeInsideRegion(WorldGenLevel level, BlockPos origin, Operation<Holder<Biome>> lookup) {
        try {
            return lookup.call(level, origin);
        } catch (RuntimeException outsideRegion) {
            // A direct holder has no registry key, which DTC already treats as "biome unknown".
            return Holder.direct(null);
        }
    }
}
