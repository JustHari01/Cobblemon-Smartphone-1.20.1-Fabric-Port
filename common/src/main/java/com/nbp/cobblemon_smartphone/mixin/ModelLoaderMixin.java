package com.nbp.cobblemon_smartphone.mixin;

import com.nbp.cobblemon_smartphone.item.SmartphoneColor;
import com.nbp.cobblemon_smartphone.skin.SmartphoneSkinRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.resources.model.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Map;

@Mixin(ModelBakery.class)
public abstract class ModelLoaderMixin {

    @Shadow
    public abstract UnbakedModel getModel(ResourceLocation resourceLocation);

    @Invoker("loadTopLevel")
    public abstract void smartphone$invokeLoadTopLevel(ModelResourceLocation modelId);

    @Inject(method = "<init>", at = @At("TAIL"))
    public void smartphone$init(
            BlockColors blockColors,
            ProfilerFiller profiler,
            Map<ResourceLocation, BlockModel> jsonUnbakedModels,
            Map<ResourceLocation, List<ModelBakery.LoadedJson>> blockStates,
            CallbackInfo ci
    ) {
        // Para cada cor do seu enum, registramos os 2 modelos (2D e 3D)
        for (SmartphoneColor color : SmartphoneColor.getEntries()) {
            // Modelo 2D
            ResourceLocation inventoryLocation = color.getInventoryModelPath();
            ModelResourceLocation inventoryModelId = new ModelResourceLocation(inventoryLocation, "inventory");
            this.smartphone$invokeLoadTopLevel(inventoryModelId);

            // Modelo 3D
            ResourceLocation handLocation = color.getHandModelPath();
            ModelResourceLocation handModelId = new ModelResourceLocation(handLocation, "inventory");
            this.smartphone$invokeLoadTopLevel(handModelId);

            // Modelo 3D do Rotom para cada cor
            ResourceLocation rotomColorLocation = color.getRotomModelPath();
            ModelResourceLocation rotomColorModelId = new ModelResourceLocation(rotomColorLocation, "inventory");
            this.smartphone$invokeLoadTopLevel(rotomColorModelId);
        }

        // Modelo 3D do Rotom base (original / fallback)
        ResourceLocation rotomLocation = new ResourceLocation("cobblemon_smartphone", "item/rotom");
        ModelResourceLocation rotomModelId = new ModelResourceLocation(rotomLocation, "inventory");
        this.smartphone$invokeLoadTopLevel(rotomModelId);

        // Modelos customizados de skins/capinhas (Resource Packs + pasta smartphone_skins)
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.getResourceManager() != null) {
            SmartphoneSkinRegistry.reload(mc.getResourceManager());
        }
        for (ResourceLocation skinModelLoc : SmartphoneSkinRegistry.INSTANCE.getAllModelLocations()) {
            this.smartphone$invokeLoadTopLevel(new ModelResourceLocation(skinModelLoc, "inventory"));
        }
        for (ResourceLocation jsonKey : jsonUnbakedModels.keySet()) {
            String path = jsonKey.getPath();
            if ((path.startsWith("models/smartphone_skins/") || path.startsWith("models/item/smartphone_skins/"))
                    && path.endsWith(".json")) {
                String trimmed = path.substring("models/".length(), path.length() - ".json".length());
                ResourceLocation modelLoc = new ResourceLocation(jsonKey.getNamespace(), trimmed);
                this.smartphone$invokeLoadTopLevel(new ModelResourceLocation(modelLoc, "inventory"));
            }
        }
    }
}
