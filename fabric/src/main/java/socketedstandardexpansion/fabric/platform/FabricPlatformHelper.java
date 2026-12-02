package socketedstandardexpansion.fabric.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import socketedstandardexpansion.platform.services.IPlatformHelper;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class FabricPlatformHelper implements IPlatformHelper {

    private static final TagKey<EntityType<?>> BOSSES = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("c", "bosses"));

    @Override
    public List<ItemStack> getBlockDrops(Player player, Level world, BlockPos pos, BlockState state) {
        if(!(world instanceof ServerLevel)) return Collections.emptyList();
        if(state.hasBlockEntity()) return Collections.emptyList();
        if(!player.hasCorrectToolForDrops(state)) return Collections.emptyList();
        //Silk touch and fortune are handled by the block's loot table
        return Block.getDrops(state, (ServerLevel)world, pos, null, player, player.getMainHandItem());
    }

    @Override
    public boolean isShield(ItemStack stack, LivingEntity entity) {
        return stack.getUseAnimation() == UseAnim.BLOCK;
    }

    @Override
    public boolean isLightningStrikeCancelled(LivingEntity entity, LightningBolt bolt) {
        return false;
    }

    @Nullable
    @Override
    public Vec3 getEnderTeleportTarget(LivingEntity entity, double x, double y, double z) {
        return new Vec3(x, y, z);
    }

    /**
     * Biome dictionary types are replaced by the c: conventional biome tags, such as SNOWY to c:snowy
     */
    @Nullable
    @Override
    public TagKey<Biome> getBiomeTypeTag(String biomeType) {
        ResourceLocation id = biomeType.contains(":")
                ? ResourceLocation.tryParse(biomeType.startsWith("#") ? biomeType.substring(1) : biomeType)
                : ResourceLocation.tryParse("c:" + biomeType.toLowerCase(Locale.ROOT));
        return id == null ? null : TagKey.create(Registries.BIOME, id);
    }

    @Override
    public boolean isBoss(LivingEntity entity) {
        return entity.getType().is(BOSSES);
    }

    /**
     * Fabric has no curative items, milk removes every effect
     */
    @Override
    public boolean isCurable(MobEffectInstance effect) {
        return true;
    }
}
