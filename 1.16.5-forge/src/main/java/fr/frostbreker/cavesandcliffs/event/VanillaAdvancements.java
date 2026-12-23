package fr.frostbreker.cavesandcliffs.event;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import net.minecraft.util.ResourceLocation;

import java.util.Map;

/**
 * 1.17 and 1.18 made some vanilla advancements longer. The JSON is changed when it loads, and not replaced
 * by a file, so that several mods can add to the same advancement.
 */
public final class VanillaAdvancements {
    private static final String[] BIOMES = {"meadow", "grove", "snowy_slopes", "jagged_peaks", "frozen_peaks", "stony_peaks", "lush_caves", "dripstone_caves"};

    private VanillaAdvancements() {
    }

    public static void extend(Map<ResourceLocation, JsonElement> advancements) {
        addLike(advancements, "husbandry/bred_all_animals", "minecraft:cow", "goat", "axolotl");
        addLike(advancements, "husbandry/balanced_diet", "minecraft:apple", "glow_berries");
        addLike(advancements, "adventure/adventuring_time", "minecraft:plains", BIOMES);
    }

    /** Copies the criterion of one vanilla id for each new id. The player needs all of them. */
    private static void addLike(Map<ResourceLocation, JsonElement> advancements, String name, String model, String... ids) {
        JsonElement element = advancements.get(new ResourceLocation(name));
        if (element == null || !element.isJsonObject()) {
            return;
        }
        JsonObject advancement = element.getAsJsonObject();
        JsonObject criteria = advancement.getAsJsonObject("criteria");
        if (criteria == null) {
            return;
        }
        String copy = null;
        for (Map.Entry<String, JsonElement> entry : criteria.entrySet()) {
            String json = entry.getValue().toString();
            if (json.contains('"' + model + '"')) {
                copy = json;
                break;
            }
        }
        if (copy == null) {
            return;
        }
        JsonArray requirements = advancement.getAsJsonArray("requirements");
        for (String id : ids) {
            String full = CavesAndCliffsMod.MOD_ID + ":" + id;
            criteria.add(full, new JsonParser().parse(copy.replace('"' + model + '"', '"' + full + '"')));
            if (requirements != null) {
                JsonArray line = new JsonArray();
                line.add(full);
                requirements.add(line);
            }
        }
    }
}
