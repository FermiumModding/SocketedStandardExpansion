package socketedstandardexpansion.common.socket.gem.effect.activatable;

import socketedstandardexpansion.platform.Services;
import com.google.gson.annotations.SerializedName;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootTable;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.DeathCallback;
import socketedstandardexpansion.common.socket.gem.effect.activatable.callback.BlockBreakCallback;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketed.common.socket.gem.effect.activatable.activator.KillActivator;
import socketed.common.socket.gem.effect.activatable.activator.MultiEffectActivator;
import socketedstandardexpansion.SocketedStandardExpansionCommon;
import socketedstandardexpansion.common.socket.gem.effect.activatable.activator.BlockBreakActivator;
import socketedstandardexpansion.mixin.vanilla.ILivingEntityMixin;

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
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.effect.bonusdrops", this.rolls);
	}

	@Override
	public void performEffect(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		if(playerSource == null || effectTarget == null || playerSource.level().isClientSide()) return;
		if(callback instanceof BlockBreakCallback && effectTarget == playerSource) {
			BlockBreakCallback blockBreak = (BlockBreakCallback)callback;
			this.rollBlockDrops(playerSource, blockBreak.getWorld(), blockBreak.getPos(), blockBreak.getState());
		}
		else if(callback instanceof DeathCallback && effectTarget == ((DeathCallback)callback).getKilled()) {
			this.rollLootTable(playerSource, ((DeathCallback)callback).getKilled(), ((DeathCallback)callback).getSource());
		}
	}

	private void rollBlockDrops(Player player, Level world, BlockPos pos, BlockState state) {
		if(player.isCreative()) return;

		for(int i = 0; i < this.rolls; i++) {
			List<ItemStack> drops = Services.PLATFORM.getBlockDrops(player, world, pos, state);
			for(ItemStack drop : drops) {
				if(!drop.isEmpty()) Block.popResource(world, pos, drop);
			}
		}
	}

	private void rollLootTable(Player player, LivingEntity killedEntity, DamageSource source) {
		if(!(killedEntity instanceof Mob)) return;
		Mob killed = (Mob)killedEntity;
		if(!(killed.level() instanceof ServerLevel)) return;
		ServerLevel level = (ServerLevel)killed.level();
		if(!((ILivingEntityMixin)killed).socketedstandardexpansion$invokeShouldDropLoot()) return;
		if(!level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) return;

		ResourceLocation location = killed.getLootTable();
		if(location == null) return;

		LootTable table = level.getServer().getLootData().getLootTable(location);
		LootParams params = new LootParams.Builder(level)
				.withParameter(LootContextParams.THIS_ENTITY, killed)
				.withParameter(LootContextParams.ORIGIN, killed.position())
				.withParameter(LootContextParams.DAMAGE_SOURCE, source)
				.withOptionalParameter(LootContextParams.KILLER_ENTITY, source.getEntity())
				.withOptionalParameter(LootContextParams.DIRECT_KILLER_ENTITY, source.getDirectEntity())
				.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player)
				.withLuck(player.getLuck())
				.create(LootContextParamSets.ENTITY);

		for(int i = 0; i < this.rolls; i++) {
			for(ItemStack drop : table.getRandomItems(params)) {
				if(!drop.isEmpty()) killed.spawnAtLocation(drop, 0.0F);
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