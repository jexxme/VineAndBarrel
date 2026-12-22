package jexxme.vineandbarrel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/** The sounds a block makes: a data-driven {@link BlockSoundSet} since 26.4, in which any of them may be missing. */
public final class VBSounds
{
	private VBSounds() {
	}

	/** {@return the set's sound, or null if it has none} */
	public static @Nullable SoundEvent of(Optional<Holder<SoundEvent>> sound) {
		return sound.map(Holder::value).orElse(null);
	}

	/** The sound of placing {@code state}, as loud and high as a placed block's. */
	public static void playPlaceSound(Level level, BlockPos pos, BlockState state) {
		BlockSoundSet sounds = state.getSounds(level);
		sounds.placeSound().ifPresent(sound ->
			level.playSound(null, pos, sound.value(), SoundSource.BLOCKS, (sounds.volume() + 1.0F) / 2.0F, sounds.pitch() * 0.8F));
	}
}
