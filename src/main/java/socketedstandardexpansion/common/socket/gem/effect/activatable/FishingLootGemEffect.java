package socketedstandardexpansion.common.socket.gem.effect.activatable;

import com.google.gson.annotations.SerializedName;
import net.minecraft.client.resources.I18n;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootTableList;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.GenericEventCallback;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketed.common.socket.gem.effect.activatable.activator.MultiEffectActivator;
import socketedstandardexpansion.SocketedStandardExpansion;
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

	@SideOnly(Side.CLIENT)
	@Override
	public String getTooltipString() {
		return I18n.format("socketed.tooltip.effect.fishingloot", this.rolls);
	}

	//Rolls the vanilla fishing loot table again and pulls the loot towards the angler the same way vanilla does
	@Override
	public void performEffect(@Nullable IEffectCallback callback, EntityPlayer playerSource, EntityLivingBase effectTarget) {
		if(!(callback instanceof GenericEventCallback)) return;
		Event genericEvent = ((GenericEventCallback<?>) callback).getEvent();
		if(!(genericEvent instanceof ItemFishedEvent)) return;
		ItemFishedEvent event = (ItemFishedEvent) genericEvent;
		EntityPlayer angler = event.getEntityPlayer();
		if(angler != effectTarget || !(angler.world instanceof WorldServer)) return;
		EntityFishHook hook = event.getHookEntity();

		LootContext context = new LootContext.Builder((WorldServer) angler.world)
				.withLuck(getRodLuck(angler) + angler.getLuck())
				.withPlayer(angler)
				.withLootedEntity(hook)
				.build();

		for(int i = 0; i < this.rolls; i++) {
			for(ItemStack stack : angler.world.getLootTableManager().getLootTableFromLocation(LootTableList.GAMEPLAY_FISHING).generateLootForPools(angler.getRNG(), context)) {
				EntityItem entityItem = new EntityItem(angler.world, hook.posX, hook.posY, hook.posZ, stack);
				double dx = angler.posX - hook.posX;
				double dy = angler.posY - hook.posY;
				double dz = angler.posZ - hook.posZ;
				double dist = MathHelper.sqrt(dx * dx + dy * dy + dz * dz);
				entityItem.motionX = dx * 0.1D;
				entityItem.motionY = dy * 0.1D + MathHelper.sqrt(dist) * 0.08D;
				entityItem.motionZ = dz * 0.1D;
				angler.world.spawnEntity(entityItem);
				angler.world.spawnEntity(new EntityXPOrb(angler.world, angler.posX, angler.posY + 0.5D, angler.posZ + 0.5D, angler.getRNG().nextInt(6) + 1));
			}
		}
	}

	private static int getRodLuck(EntityPlayer angler) {
		ItemStack rod = angler.getHeldItemMainhand();
		if(!(rod.getItem() instanceof ItemFishingRod)) rod = angler.getHeldItemOffhand();
		if(!(rod.getItem() instanceof ItemFishingRod)) return 0;
		return EnchantmentHelper.getFishingLuckBonus(rod);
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
		if(this.rolls < 1) SocketedStandardExpansion.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, rolls can not be less than 1");
		else {
			if(!(this.getActivator() instanceof FishingActivator) && !(this.getActivator() instanceof MultiEffectActivator))
				SocketedStandardExpansion.LOGGER.warn("Possible invalid " + this.getTypeName() + " Effect, requires the Fishing activator to have any effect");
			return true;
		}
		return false;
	}
}