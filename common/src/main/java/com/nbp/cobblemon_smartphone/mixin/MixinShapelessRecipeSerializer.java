package com.nbp.cobblemon_smartphone.mixin;

import com.google.gson.JsonObject;
import com.nbp.cobblemon_smartphone.recipe.RecipeResultComponentCompat;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShapelessRecipe.Serializer.class)
public abstract class MixinShapelessRecipeSerializer {
    @Inject(method = "fromJson", at = @At("HEAD"))
    private void cobblemonSmartphone$normalizeResult(ResourceLocation id, JsonObject json, CallbackInfoReturnable<?> cir) {
        RecipeResultComponentCompat.normalizeResult(json);
    }

    @Inject(method = "fromJson", at = @At("RETURN"))
    private void cobblemonSmartphone$applyResultComponents(
        ResourceLocation id,
        JsonObject json,
        CallbackInfoReturnable<ShapelessRecipe> cir
    ) {
        ItemStack result = cir.getReturnValue().getResultItem(RegistryAccess.EMPTY);
        RecipeResultComponentCompat.apply(result, json);
    }
}
