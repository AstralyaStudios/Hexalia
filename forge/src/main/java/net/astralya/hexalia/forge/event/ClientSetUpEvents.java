package net.astralya.hexalia.forge.event;

import net.astralya.hexalia.particle.custom.VeilrootPortalParticleProvider;
import net.astralya.hexalia.HexaliaMod;
import net.astralya.hexalia.block.ModBlocks;
import net.astralya.hexalia.block.entity.ModBlockEntityTypes;
import net.astralya.hexalia.client.renderer.blockentity.*;
import net.astralya.hexalia.particle.ModParticleType;
import net.astralya.hexalia.particle.custom.GaleGustParticle;
import net.astralya.hexalia.particle.custom.*;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = HexaliaMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetUpEvents {
    @SubscribeEvent
    public static void registerHerbJarRenderLayer(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemBlockRenderTypes.setRenderLayer(ModBlocks.HERB_JAR.get(), RenderType.translucent()));
    }

    @SubscribeEvent
    public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
        event.registerSpecial(ModParticleType.GALE_BURST.get(), GaleGustParticle.burst());
        event.registerSpriteSet(ModParticleType.GALE_GUST.get(), GaleGustParticle::gust);
        event.registerSpriteSet(ModParticleType.SPORE.get(), SporeParticle.Factory::new);
        event.registerSpriteSet(ModParticleType.INFUSED_BUBBLES.get(), InfusedBubbleParticle.Provider::new);
        event.registerSpriteSet(ModParticleType.LEAVES.get(), LeavesParticle.Factory::new);
    event.registerSpriteSet(ModParticleType.FIREFLY.get(), FireflyParticle.Factory::new);
        event.registerSpriteSet(ModParticleType.SPARKLE.get(), SparkleParticle.Factory::new);
        event.registerSpriteSet(ModParticleType.CACOFEY_DUST.get(), CacofeyDustParticle.Factory::new);
        event.registerSpriteSet(ModParticleType.VEILROOT_PORTAL.get(), VeilrootPortalParticleProvider::new);
        event.registerSpriteSet(ModParticleType.HEX_MOTES.get(), HexMoteParticle.Factory::new);
        event.registerSpriteSet(ModParticleType.RITUAL_GLYPH.get(), net.astralya.hexalia.particle.custom.RitualGlyphParticle.Factory::new);
        event.registerSpriteSet(ModParticleType.CELESTIAL_GLYPH.get(), net.astralya.hexalia.particle.custom.RitualGlyphParticle.Factory::new);
        event.registerSpriteSet(ModParticleType.SUMMONING_GLYPH.get(), net.astralya.hexalia.particle.custom.RitualGlyphParticle.Factory::new);
        event.registerSpriteSet(ModParticleType.CACOFEY_DUST_HELD.get(), CacofeyDustHeldParticle.Factory::new);
    }

    @SubscribeEvent
    public static void registerBER(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntityTypes.RITUAL_TABLE.get(), RitualTableBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.RITUAL_BRAZIER.get(), RitualBrazierBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.SHELF.get(), ShelfBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.HERB_JAR.get(), HerbJarBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.CENSER.get(), CenserBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.MORTAR_AND_PESTLE.get(), MortarAndPestleBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.SMALL_CAULDRON.get(), SmallCauldronBlockEntityRenderer::new);

        event.registerBlockEntityRenderer(ModBlockEntityTypes.MOD_SIGN.get(), SignRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.MOD_HANGING_SIGN.get(), HangingSignRenderer::new);
    }

    @SubscribeEvent
    public static void registerColoredBlock(RegisterColorHandlersEvent.Block event) {
        event.register((pState, pLevel, pPos, pTintIndex) -> pLevel != null && pPos != null
        ? BiomeColors.getAverageFoliageColor(pLevel, pPos) : FoliageColor.getDefaultColor(),
                ModBlocks.WILLOW_LEAVES.get(),
                ModBlocks.HANGING_WILLOW_LEAVES.get(),
                ModBlocks.HANGING_WILLOW_LEAVES_PLANT.get());
    }

    @SubscribeEvent
    public static void registerColoredItems(RegisterColorHandlersEvent.Item event) {
        event.register((pStack, pTintIndex) -> {
            BlockState state = ((BlockItem)pStack.getItem()).getBlock().defaultBlockState();
            return event.getBlockColors().getColor(state, null, null, pTintIndex);
        }, ModBlocks.WILLOW_LEAVES.get(),
                ModBlocks.HANGING_WILLOW_LEAVES.get());
    }
}
