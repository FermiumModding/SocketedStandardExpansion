package socketedstandardexpansion.common.socket.gem.effect.activatable;

import com.google.gson.annotations.SerializedName;
import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import socketedstandardexpansion.platform.Services;
import net.minecraft.world.effect.MobEffectInstance;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CleanseGemEffect extends ActivatableGemEffect {

	public static final String TYPE_NAME = "Cleanse";

	public enum CleanseType {
		HARMFUL,
		BENEFICIAL,
		ALL
	}

	@SerializedName("Cleanse Type")
	private CleanseType cleanseType;

	@SerializedName("Potion Name")
	private final String potionName;

	private transient MobEffect potion;

	public CleanseGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, CleanseType cleanseType, @Nullable String potionName, String tooltipKey) {
		super(slotType, activator, targets, tooltipKey);
		this.cleanseType = cleanseType;
		this.potionName = potionName;
	}

	@Override
	public Component getTooltipComponent() {
		if(this.potion != null) return Component.translatable("socketed.tooltip.effect.cleanse.potion", Component.translatable(this.potion.getDescriptionId()));
		return Component.translatable("socketed.tooltip.effect.cleanse." + this.cleanseType.name().toLowerCase(Locale.ROOT));
	}

	@Override
	public void performEffect(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		if(playerSource == null || effectTarget == null || playerSource.level().isClientSide()) return;

		if(this.potion != null) {
			effectTarget.removeEffect(this.potion);
			return;
		}

		List<MobEffectInstance> effects = new ArrayList<>(effectTarget.getActiveEffects());
		for(MobEffectInstance effect : effects) {
			//Skip removing effects that are set as not being curable
			if(!Services.PLATFORM.isCurable(effect)) continue;
			boolean harmful = effect.getEffect().getCategory() == MobEffectCategory.HARMFUL;
			if(this.cleanseType == CleanseType.ALL || (this.cleanseType == CleanseType.HARMFUL) == harmful) {
				effectTarget.removeEffect(effect.getEffect());
			}
		}
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Cleanse Type: Optional, default HARMFUL
	 * Potion Name: Optional, overrides Cleanse Type
	 */
	@Override
	public boolean validate() {
		if(super.validate()) {
			if(this.cleanseType == null) this.cleanseType = CleanseType.HARMFUL;
			if(this.potionName != null && !this.potionName.isEmpty()) {
				ResourceLocation id = ResourceLocation.tryParse(this.potionName);
				this.potion = id == null ? null : BuiltInRegistries.MOB_EFFECT.get(id);
				if(this.potion == null) {
					SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, " + this.potionName + ", potion does not exist");
					return false;
				}
			}
			return true;
		}
		return false;
	}
}