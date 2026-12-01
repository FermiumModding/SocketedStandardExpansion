package socketedstandardexpansion.forge.platform;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;
import socketed.api.util.SocketedUtil;
import socketedstandardexpansion.platform.services.IPlatformHelper;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class ForgePlatformHelper implements IPlatformHelper {

    @Override
    public List<ItemStack> getBlockDrops(EntityPlayer player, World world, BlockPos pos, IBlockState state) {
        Block block = state.getBlock();
        if(block.hasTileEntity(state)) return Collections.emptyList();
        if(!ForgeHooks.canHarvestBlock(block, player, world, pos)) return Collections.emptyList();

        ItemStack tool = player.getHeldItemMainhand();
        if(EnchantmentHelper.getEnchantmentLevel(Enchantments.SILK_TOUCH, tool) > 0 && block.canSilkHarvest(world, pos, state, player)) {
            ItemStack silkDrop = SocketedUtil.getStackForBlock(state);
            return silkDrop.isEmpty() ? Collections.emptyList() : Collections.singletonList(silkDrop);
        }
        NonNullList<ItemStack> drops = NonNullList.create();
        block.getDrops(drops, world, pos, state, EnchantmentHelper.getEnchantmentLevel(Enchantments.FORTUNE, tool));
        return drops;
    }

    @Override
    public boolean isShield(ItemStack stack, EntityLivingBase entity) {
        return stack.getItem().isShield(stack, entity);
    }

    @Override
    public boolean isLightningStrikeCancelled(EntityLivingBase entity, EntityLightningBolt bolt) {
        return ForgeEventFactory.onEntityStruckByLightning(entity, bolt);
    }

    @Nullable
    @Override
    public Vec3d getEnderTeleportTarget(EntityLivingBase entity, double x, double y, double z) {
        EnderTeleportEvent event = new EnderTeleportEvent(entity, x, y, z, 0.0F);
        if(MinecraftForge.EVENT_BUS.post(event)) return null;
        return new Vec3d(event.getTargetX(), event.getTargetY(), event.getTargetZ());
    }

    @Override
    public boolean isBiomeTypeValid(String biomeType) {
        return BiomeDictionary.Type.getAll().stream().anyMatch(type -> type.getName().equals(biomeType));
    }

    @Override
    public boolean biomeHasType(Biome biome, String biomeType) {
        return BiomeDictionary.hasType(biome, BiomeDictionary.Type.getType(biomeType));
    }
}
