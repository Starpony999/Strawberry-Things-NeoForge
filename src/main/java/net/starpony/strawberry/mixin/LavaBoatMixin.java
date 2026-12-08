package net.starpony.strawberry.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.material.FluidState;
import net.starpony.strawberry.entity.ModBoatEntity;
import net.starpony.strawberry.entity.ModChestBoatEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Boat.class)
public abstract class LavaBoatMixin {
    @Inject(method = "getStatus", at = @At("RETURN"), cancellable = true)
    private void strawberry$floatBloodwoodBoatsOnLava(CallbackInfoReturnable<Boat.Status> cir) {
        Boat boat = (Boat) (Object) this;
        if (strawberry$isBloodwoodBoat(boat) && boat.isInLava()) {
            cir.setReturnValue(Boat.Status.IN_WATER);
        }
    }

    @Inject(method = "getWaterLevelAbove", at = @At("RETURN"), cancellable = true)
    private void strawberry$useLavaSurfaceForBloodwoodBoats(CallbackInfoReturnable<Float> cir) {
        Boat boat = (Boat) (Object) this;
        if (!strawberry$isBloodwoodBoat(boat) || !boat.isInLava()) {
            return;
        }

        var bounds = boat.getBoundingBox();
        double surfaceY = Double.NEGATIVE_INFINITY;
        int minX = Mth.floor(bounds.minX);
        int maxX = Mth.floor(bounds.maxX);
        int minY = Mth.floor(bounds.minY);
        int maxY = Mth.floor(bounds.maxY);
        int minZ = Mth.floor(bounds.minZ);
        int maxZ = Mth.floor(bounds.maxZ);

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    FluidState fluid = boat.level().getFluidState(pos);
                    if (fluid.is(FluidTags.LAVA)) {
                        surfaceY = Math.max(surfaceY, y + fluid.getHeight(boat.level(), pos));
                    }
                }
            }
        }

        if (surfaceY != Double.NEGATIVE_INFINITY) {
            cir.setReturnValue((float) (surfaceY - boat.getY()));
        }
    }

    private static boolean strawberry$isBloodwoodBoat(Boat boat) {
        if (boat instanceof ModBoatEntity modBoat) {
            return modBoat.getModVariant() == ModBoatEntity.Type.BLOODWOOD;
        }
        return boat instanceof ModChestBoatEntity chestBoat
                && chestBoat.getModVariant() == ModBoatEntity.Type.BLOODWOOD;
    }
}
