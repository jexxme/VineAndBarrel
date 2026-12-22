package jexxme.vineandbarrel.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import jexxme.vineandbarrel.barrel.BarrelDispenserBehaviors;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/** A dispenser facing an Aging Barrel taps it and pours into it, whatever its item does elsewhere (B13). */
@Mixin(DispenserBlock.class)
abstract class DispenserBlockMixin
{
	@ModifyReturnValue(method = "getDispenseMethods", at = @At("RETURN"))
	private List<DispenseBehavior> vineandbarrel$atBarrel(List<DispenseBehavior> before, ServerLevel level, ItemStack stack) {
		return BarrelDispenserBehaviors.withBarrel(stack, before);
	}
}
