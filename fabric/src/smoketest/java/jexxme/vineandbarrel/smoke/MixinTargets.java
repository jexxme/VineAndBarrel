package jexxme.vineandbarrel.smoke;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.service.MixinService;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads every class our mixins change. Minecraft loads most of them only when they are needed, so a mixin that no longer
 * fits a new Minecraft version would otherwise crash the game late: when the inventory opens, or a sign is drawn.
 */
final class MixinTargets
{
	private static final List<String> CONFIGS = List.of("vineandbarrel.mixins.json", "vineandbarrel.fabric.mixins.json");

	/** What is wrong with them, or null. */
	static String problems() {
		List<String> problems = new ArrayList<>();
		int loaded = 0;
		for (String config : CONFIGS) {
			try (InputStream in = MixinTargets.class.getClassLoader().getResourceAsStream(config)) {
				JsonObject json = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
				for (String side : List.of("mixins", "client")) {
					for (JsonElement mixin : json.getAsJsonArray(side)) {
						loaded += load(json.get("package").getAsString() + "." + mixin.getAsString(), problems);
					}
				}
			} catch (IOException | ClassNotFoundException e) {
				problems.add(config + ": " + e);
			}
		}
		if (loaded == 0) {
			problems.add("no mixin target found");
		}
		return problems.isEmpty() ? null : String.join("; ", problems);
	}

	private static int load(String mixin, List<String> problems) throws IOException, ClassNotFoundException {
		int loaded = 0;
		ClassNode node = MixinService.getService().getBytecodeProvider().getClassNode(mixin);
		for (AnnotationNode annotation : node.invisibleAnnotations) {
			if (!annotation.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;")) {
				continue;
			}
			for (int i = 0; i < annotation.values.size(); i += 2) {
				String key = (String) annotation.values.get(i);
				if (!key.equals("value") && !key.equals("targets")) {
					continue;
				}
				for (Object target : (List<?>) annotation.values.get(i + 1)) {
					String name = target instanceof Type type ? type.getClassName() : target.toString().replace('/', '.');
					try {
						Class.forName(name, false, MixinTargets.class.getClassLoader());
						loaded++;
					} catch (ClassNotFoundException e) {
						// Named as text: a class of a mod that isn't installed here
						if (target instanceof Type) {
							problems.add(mixin + ": no class " + name);
						}
					} catch (RuntimeException | LinkageError e) {
						Throwable cause = e;
						while (cause.getCause() != null) {
							cause = cause.getCause();
						}
						problems.add(mixin + ": " + cause.getMessage());
					}
				}
			}
		}
		return loaded;
	}

	private MixinTargets() {
	}
}
