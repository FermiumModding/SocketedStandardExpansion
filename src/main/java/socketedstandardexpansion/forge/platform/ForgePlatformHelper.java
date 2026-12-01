package socketedstandardexpansion.forge.platform;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;
import socketedstandardexpansion.platform.services.IPlatformHelper;

import javax.annotation.Nullable;

public class ForgePlatformHelper implements IPlatformHelper {

    @Override
    public boolean canHarvestBlock(EntityPlayer player, World world, BlockPos pos) {
        return ForgeHooks.canHarvestBlock(world.getBlockState(pos).getBlock(), player, world, pos);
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
