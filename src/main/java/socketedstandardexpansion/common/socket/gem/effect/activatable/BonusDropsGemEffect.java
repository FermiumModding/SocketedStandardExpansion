package socketedstandardexpansion.common.socket.gem.effect.activatable;

import socketedstandardexpansion.platform.Services;
import com.google.gson.annotations.SerializedName;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootTable;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.DeathCallback;
import socketedstandardexpansion.common.socket.gem.effect.activatable.callback.BlockBreakCallback;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketed.api.util.SocketedUtil;
import socketed.common.socket.gem.effect.activatable.activator.KillActivator;
import socketed.common.socket.gem.effect.activatable.activator.MultiEffectActivator;
import socketedstandardexpansion.SocketedStandardExpansionCommon;
import socketedstandardexpansion.common.socket.gem.effect.activatable.activator.BlockBreakActivator;
import socketedstandardexpansion.mixin.vanilla.IEntityLivingBaseMixin;
import socketedstandardexpansion.mixin.vanilla.IEntityLivingMixin;

import javax.annotation.Nullable;
import java.util.List;

public class BonusDropsGemEffect extends ActivatableGemEffect {

	public static final String TYPE_NAME = "Bonus Drops";

	@SerializedName("Rolls")
	private Integer rolls;

	public BonusDropsGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, int rolls, String tooltipKey) {
		super(slotType, activator, targets, tooltipKey);
		this.rolls = rolls;
	}

	@Override
	public ITextComponent getTooltipComponent() {
		return new TextComponentTranslation("socketed.tooltip.effect.bonusdrops", this.rolls);
	}

	@Override
	public void performEffect(@Nullable IEffectCallback callback, EntityPlayer playerSource, EntityLivingBase effectTarget) {
		if(playerSource == null || effectTarget == null || playerSource.world.isRemote) return;
		if(callback instanceof BlockBreakCallback && effectTarget == playerSource) {
			BlockBreakCallback blockBreak = (BlockBreakCallback)callback;
			this.rollBlockDrops(playerSource, blockBreak.getWorld(), blockBreak.getPos(), blockBreak.getState());
		}
		else if(callback instanceof DeathCallback && effectTarget == ((DeathCallback)callback).getKilled()) {
			this.rollLootTable(playerSource, ((DeathCallback)callback).getKilled(), ((DeathCallback)callback).getSource());
		}
	}

	private void rollBlockDrops(EntityPlayer player, World world, BlockPos pos, IBlockState state) {
		Block block = state.getBlock();
		if(player.isCreative()) return;
		if(block.hasTileEntity(state)) return;
		if(!Services.PLATFORM.canHarvestBlock(player, world, pos)) return;

		ItemStack tool = player.getHeldItemMainhand();
		boolean silkTouch = EnchantmentHelper.getEnchantmentLevel(Enchantments.SILK_TOUCH, tool) > 0 && block.canSilkHarvest(world, pos, state, player);
		int fortune = EnchantmentHelper.getEnchantmentLevel(Enchantments.FORTUNE, tool);

		for(int i = 0; i < this.rolls; i++) {
			if(silkTouch) {
				ItemStack silkDrop = SocketedUtil.getStackForBlock(state);
				if(!silkDrop.isEmpty()) Block.spawnAsEntity(world, pos, silkDrop);
			}
			else {
				NonNullList<ItemStack> drops = NonNullList.create();
				block.getDrops(drops, world, pos, state, fortune);
				for(ItemStack drop : drops) {
					if(!drop.isEmpty()) Block.spawnAsEntity(world, pos, drop);
				}
			}
		}
	}

	private void rollLootTable(EntityPlayer player, EntityLivingBase killedEntity, DamageSource source) {
		if(!(killedEntity instanceof EntityLiving)) return;
		EntityLiving killed = (EntityLiving)killedEntity;
		if(!(killed.world instanceof WorldServer)) return;
		if(!((IEntityLivingBaseMixin)killed).socketedstandardexpansion$invokeCanDropLoot()) return;
		if(!killed.world.getGameRules().getBoolean("doMobLoot")) return;

		ResourceLocation location = ((IEntityLivingMixin)killed).socketedstandardexpansion$getDeathLootTable();
		if(location == null) location = ((IEntityLivingMixin)killed).socketedstandardexpansion$invokeGetLootTable();
		if(location == null) return;

		LootTable table = killed.world.getLootTableManager().getLootTableFromLocation(location);
		LootContext context = new LootContext.Builder((WorldServer)killed.world)
				.withLootedEntity(killed)
				.withDamageSource(source)
				.withPlayer(player)
				.withLuck(player.getLuck())
				.build();

		for(int i = 0; i < this.rolls; i++) {
			for(ItemStack drop : table.generateLootForPools(killed.getRNG(), context)) {
				if(!drop.isEmpty()) killed.entityDropItem(drop, 0.0F);
			}
		}
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Rolls: Optional, default 1
	 */
	@Override
	public boolean validate() {
		if(super.validate()) {
			if(this.rolls == null) this.rolls = 1;
			if(this.rolls < 1) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, rolls can not be less than 1");
			else {
				GenericActivator activator = this.getActivator();
				if(!(activator instanceof BlockBreakActivator) && !(activator instanceof KillActivator) && !(activator instanceof MultiEffectActivator)) {
					SocketedStandardExpansionCommon.LOGGER.warn("Possible invalid " + this.getTypeName() + " Effect, requires the Block Break or Kill activator to have any effect");
				}
				return true;
			}
		}
		return false;
	}
}