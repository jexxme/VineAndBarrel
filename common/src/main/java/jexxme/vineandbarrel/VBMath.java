package jexxme.vineandbarrel;

/** Clamping as Minecraft did it until 26.3 (its Mth.clamp): unlike Math.clamp it never throws when min is above max. */
public final class VBMath
{
	private VBMath() {
	}

	public static int clamp(int value, int min, int max) {
		return Math.min(Math.max(value, min), max);
	}

	public static float clamp(float value, float min, float max) {
		return value < min ? min : Math.min(value, max);
	}

	public static double clamp(double value, double min, double max) {
		return value < min ? min : Math.min(value, max);
	}
}
