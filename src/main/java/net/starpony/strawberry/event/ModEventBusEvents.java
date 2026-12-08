package net.starpony.strawberry.event;

import net.starpony.strawberry.Strawberry;
import net.starpony.strawberry.entity.ModEntities;
import net.starpony.strawberry.entity.client.MoobloomModel;
import net.starpony.strawberry.util.ModParticleTypes;
import net.starpony.strawberry.entity.MoobloomEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.minecraft.client.particle.FlameParticle;
import net.starpony.strawberry.entity.ModBoatEntity;
import net.starpony.strawberry.entity.client.ModBoatRenderer;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;

@EventBusSubscriber(modid = Strawberry.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class ModEventBusEvents {
    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MoobloomModel.LAYER_LOCATION, MoobloomModel::createBodyLayer);
            for (ModBoatEntity.Type type : ModBoatEntity.Type.values()) {
                event.registerLayerDefinition(ModBoatRenderer.createBoatModelName(type), BoatModel::createBodyModel);
                event.registerLayerDefinition(ModBoatRenderer.createChestBoatModelName(type), ChestBoatModel::createBodyModel);
            }
        }

    @SubscribeEvent
    public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticleTypes.CRYSTAL_FLAME.get(), FlameParticle.Provider::new);
        event.registerSpriteSet(ModParticleTypes.THULITE_FLAME.get(), FlameParticle.Provider::new);
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.MOOBLOOM.get(), MoobloomEntity.createAttributes().build());
    }
}
