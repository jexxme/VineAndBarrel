package jexxme.vineandbarrel.barrel;

import com.mojang.serialization.MapCodec;
import jexxme.vineandbarrel.drink.DrinkItems;
import jexxme.vineandbarrel.kettle.BaseItems;
import jexxme.vineandbarrel.tag.VBTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * B13: a dispenser facing an Aging Barrel taps a serving with an empty mug or wine glass, and pours in a bottle or bucket
 * of base (like dispensers filling bottles and buckets). Facing anything else, these items do what they did before: ours
 * is only tried first (DispenserBlockMixin). A refused item stays in the dispenser and the dispenser clicks, like
 * vanilla's failed dispenses.
 */
public final class BarrelDispenserBehaviors
{
	private static final Map<Item, DispenseBehavior> AT_BARREL = new HashMap<>();

	private BarrelDispenserBehaviors() {
	}

	/** Once, after every mod has registered its items (NeoForge: common setup; Fabric: when the first server starts). */
	public static void register() {
		AT_BARREL.put(DrinkItems.MUG.get(), new AtBarrel(true));
		AT_BARREL.put(DrinkItems.WINE_GLASS.get(), new AtBarrel(true));
		List<Item> bases = new ArrayList<>(BaseItems.all());
		// FD's drinks that ferment here (§5.2), only when Farmer's Delight is installed
		for (String fd : List.of("apple_cider", "melon_juice")) {
			BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath(VBTags.FARMERS_DELIGHT, fd)).ifPresent(bases::add);
		}
		bases.forEach(base -> AT_BARREL.put(base, new AtBarrel(false)));
	}

	/** {@return what a dispenser does with this stack, in order: ours at a barrel first, then what it did before} */
	public static List<DispenseBehavior> withBarrel(ItemStack stack, List<DispenseBehavior> before) {
		DispenseBehavior atBarrel = AT_BARREL.get(stack.getItem());
		if (atBarrel == null) {
			return before;
		}
		List<DispenseBehavior> all = new ArrayList<>(before.size() + 1);
		all.add(atBarrel);
		all.addAll(before);
		return all;
	}

	/** Taps the barrel in front of the dispenser, or pours into it; passes when there is none. */
	private record AtBarrel(boolean vessel) implements DispenseBehavior
	{
		@Override
		public DispenseResult execute(BlockSource source, ItemStack dispensed) {
			BlockPos target = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
			if (!(source.level().getBlockEntity(target) instanceof AgingBarrelBlockEntity barrel)) {
				return DispenseResult.failure();
			}
			// The barrel works on a copy; consumeWithRemainder takes the item and keeps the result in the dispenser
			ItemStack result = vessel ? barrel.tap(dispensed.copy(), null) : barrel.pour(dispensed.copy(), null);
			if (result == null || vessel && result.isEmpty()) {
				return DispenseResult.stoppingFailure();
			}
			source.level().gameEvent(null, vessel ? GameEvent.FLUID_PICKUP : GameEvent.FLUID_PLACE, target);
			return DispenseBehavior.consumeWithRemainder(source, dispensed, result);
		}

		/** Never saved: it is not in the game's data-driven behaviours, only tried before them. */
		@Override
		public MapCodec<AtBarrel> codec() {
			return MapCodec.unit(this);
		}
	}
}
