package socketedstandardexpansion.forge.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import socketedstandardexpansion.platform.services.IPlatformHelper;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class ForgePlatformHelper implements IPlatformHelper {

    @Override
    public List<ItemStack> getBlockDrops(Player player, Level world, BlockPos pos, BlockState state) {
        if(!(world instanceof ServerLevel)) return Collections.emptyList();
        if(state.hasBlockEntity()) return Collections.emptyList();
        if(!state.canHarvestBlock(world, pos, player)) return Collections.emptyList();
        //Silk touch and fortune are handled by the block's loot table
        return Block.getDrops(state, (ServerLevel)world, pos, null, player, player.getMainHandItem());
    }

    @Override
    public boolean isShield(ItemStack stack, LivingEntity entity) {
        return stack.canPerformAction(ToolActions.SHIELD_BLOCK);
    }

    @Override
    public boolean isLightningStrikeCancelled(LivingEntity entity, LightningBolt bolt) {
        return ForgeEventFactory.onEntityStruckByLightning(entity, bolt);
    }

    @Nullable
    @Override
    public Vec3 getEnderTeleportTarget(LivingEntity entity, double x, double y, double z) {
        EntityTeleportEvent.EnderEntity event = ForgeEventFactory.onEnderTeleport(entity, x, y, z);
        if(event.isCanceled()) return null;
        return new Vec3(event.getTargetX(), event.getTargetY(), event.getTargetZ());
    }

    /**
     * Biome dictionary types are replaced by the forge:is_ biome tags, such as SNOWY to forge:is_snowy
     */
    @Nullable
    @Override
    public TagKey<Biome> getBiomeTypeTag(String biomeType) {
        ResourceLocation id = biomeType.contains(":")
                ? ResourceLocation.tryParse(biomeType.startsWith("#") ? biomeType.substring(1) : biomeType)
                : ResourceLocation.tryParse("forge:is_" + biomeType.toLowerCase(Locale.ROOT));
        return id == null ? null : TagKey.create(Registries.BIOME, id);
    }

    @Override
    public boolean isBoss(LivingEntity entity) {
        return entity.getType().is(Tags.EntityTypes.BOSSES);
    }

    @Override
    public boolean isCurable(MobEffectInstance effect) {
        return !effect.getCurativeItems().isEmpty();
    }
}
