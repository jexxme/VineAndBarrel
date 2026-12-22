package jexxme.vineandbarrel.mixin;

import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

/** What a dispenser does with a stack, for the GameTests. */
@Mixin(DispenserBlock.class)
public interface DispenserBlockAccessor
{
	@Invoker("getDispenseMethods")
	List<DispenseBehavior> vineandbarrel$getDispenseMethods(ServerLevel level, ItemStack stack);
}
