package socketedstandardexpansion.common.socket.gem.effect.activatable;

import com.google.gson.annotations.SerializedName;
import net.minecraft.network.chat.Component;

import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketedstandardexpansion.common.socket.gem.effect.activatable.callback.FishingCallback;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketed.common.socket.gem.effect.activatable.activator.MultiEffectActivator;
import socketedstandardexpansion.SocketedStandardExpansionCommon;
import socketedstandardexpansion.common.socket.gem.effect.activatable.activator.FishingActivator;

import javax.annotation.Nullable;
import java.util.List;

public class FishingLootGemEffect extends ActivatableGemEffect {

	public static final String TYPE_NAME = "Fishing Loot";

	@SerializedName("Rolls")
	protected Integer rolls;

	public FishingLootGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, int rolls, String tooltipKey) {
		super(slotType, activator, targets, tooltipKey);
		this.rolls = rolls;
	}

	@Override
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.effect.fishingloot", this.rolls);
	}

	//Rolls the vanilla fishing loot table again and pulls the loot towards the angler the same way vanilla does
	@Override
	public void performEffect(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		if(!(callback instanceof FishingCallback)) return;
		FishingCallback fishing = (FishingCallback)callback;
		Player angler = fishing.getAngler();
		if(angler != effectTarget || !(angler.level() instanceof ServerLevel)) return;
		FishingHook hook = fishing.getHook();
		ServerLevel level = (ServerLevel)angler.level();
		ItemStack rod = getRod(angler);

		LootParams params = new LootParams.Builder(level)
				.withParameter(LootContextParams.ORIGIN, hook.position())
				.withParameter(LootContextParams.TOOL, rod)
				.withParameter(LootContextParams.THIS_ENTITY, hook)
				.withLuck((rod.isEmpty() ? 0 : EnchantmentHelper.getFishingLuckBonus(rod)) + angler.getLuck())
				.create(LootContextParamSets.FISHING);
		LootTable table = level.getServer().getLootData().getLootTable(BuiltInLootTables.FISHING);

		for(int i = 0; i < this.rolls; i++) {
			for(ItemStack stack : table.getRandomItems(params)) {
				ItemEntity entityItem = new ItemEntity(level, hook.getX(), hook.getY(), hook.getZ(), stack);
				double dx = angler.getX() - hook.getX();
				double dy = angler.getY() - hook.getY();
				double dz = angler.getZ() - hook.getZ();
				entityItem.setDeltaMovement(dx * 0.1D, dy * 0.1D + Math.sqrt(Math.sqrt(dx * dx + dy * dy + dz * dz)) * 0.08D, dz * 0.1D);
				level.addFreshEntity(entityItem);
				level.addFreshEntity(new ExperienceOrb(level, angler.getX(), angler.getY() + 0.5D, angler.getZ() + 0.5D, angler.getRandom().nextInt(6) + 1));
			}
		}
	}

	private static ItemStack getRod(Player angler) {
		ItemStack rod = angler.getMainHandItem();
		if(!(rod.getItem() instanceof FishingRodItem)) rod = angler.getOffhandItem();
		if(!(rod.getItem() instanceof FishingRodItem)) return ItemStack.EMPTY;
		return rod;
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
		if(!super.validate()) return false;
		if(this.rolls == null) this.rolls = 1;
		if(this.rolls < 1) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, rolls can not be less than 1");
		else {
			if(!(this.getActivator() instanceof FishingActivator) && !(this.getActivator() instanceof MultiEffectActivator))
				SocketedStandardExpansionCommon.LOGGER.warn("Possible invalid " + this.getTypeName() + " Effect, requires the Fishing activator to have any effect");
			return true;
		}
		return false;
	}
}