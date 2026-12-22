package jexxme.vineandbarrel.neoforge;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

/** A block's menu that also tells the client where the block is. */
record MenuProviderAt(MenuProvider provider, BlockPos pos) implements MenuProvider
{
	@Override
	public Component getDisplayName() {
		return provider.getDisplayName();
	}

	@Override
	public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
		return provider.createMenu(containerId, inventory, player);
	}

	@Override
	public boolean shouldTriggerClientSideContainerClosingOnOpen() {
		return provider.shouldTriggerClientSideContainerClosingOnOpen();
	}

	@Override
	public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
		buffer.writeBlockPos(pos);
	}
}
