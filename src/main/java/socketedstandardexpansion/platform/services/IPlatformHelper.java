package socketedstandardexpansion.platform.services;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

import javax.annotation.Nullable;

public interface IPlatformHelper {

    boolean canHarvestBlock(EntityPlayer player, World world, BlockPos pos);

    /**
     * @return true if the strike was cancelled by the loader's event
     */
    boolean isLightningStrikeCancelled(EntityLivingBase entity, EntityLightningBolt bolt);

    /**
     * @return the possibly modified teleport target, or null if the teleport was cancelled by the loader's event
     */
    @Nullable
    Vec3d getEnderTeleportTarget(EntityLivingBase entity, double x, double y, double z);

    boolean isBiomeTypeValid(String biomeType);

    boolean biomeHasType(Biome biome, String biomeType);
}
