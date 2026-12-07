package com.nbp.cobblemon_smartphone.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.item.ItemStack;

/** Adapts 1.21 item-stack recipe results to the NBT representation used on 1.20.1. */
public final class RecipeResultComponentCompat {
    private static final String CUSTOM_DATA_TAG = "cobblemon_smartphone:custom_data";
    private static final String DYED_COLOR_TAG = "cobblemon_smartphone:dyed_color";

    private RecipeResultComponentCompat() {}

    public static void normalizeResult(JsonObject recipeJson) {
        JsonElement resultElement = recipeJson.get("result");
        if (resultElement == null || !resultElement.isJsonObject()) return;
        JsonObject result = resultElement.getAsJsonObject();
        if (!result.has("item") && result.has("id")) {
            result.add("item", result.get("id"));
        }
    }

    public static void apply(ItemStack resultStack, JsonObject recipeJson) {
        if (resultStack == null || resultStack.isEmpty()) return;
        JsonElement resultElement = recipeJson.get("result");
        if (resultElement == null || !resultElement.isJsonObject()) return;
        JsonObject result = resultElement.getAsJsonObject();
        JsonElement componentsElement = result.get("components");
        if (componentsElement == null || !componentsElement.isJsonObject()) return;

        JsonObject components = componentsElement.getAsJsonObject();
        CompoundTag stackTag = resultStack.getOrCreateTag();

        JsonElement customDataElement = components.get("minecraft:custom_data");
        if (customDataElement != null && customDataElement.isJsonObject()) {
            try {
                stackTag.put(CUSTOM_DATA_TAG, TagParser.parseTag(customDataElement.toString()));
            } catch (Exception ignored) {
                // Invalid optional component data leaves the ordinary recipe result intact.
            }
        }

        JsonElement dyedColorElement = components.get("minecraft:dyed_color");
        if (dyedColorElement != null && dyedColorElement.isJsonObject()) {
            JsonElement rgb = dyedColorElement.getAsJsonObject().get("rgb");
            if (rgb != null && rgb.isJsonPrimitive() && rgb.getAsJsonPrimitive().isNumber()) {
                stackTag.putInt(DYED_COLOR_TAG, rgb.getAsInt());
            }
        }
    }
}
