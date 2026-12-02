package socketedstandardexpansion.common.socket.gem.effect.activatable;

import com.google.gson.annotations.SerializedName;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class PotionGemEffect extends ActivatableGemEffect {
    
    public static final String TYPE_NAME = "Potion";
    
    @SerializedName("Potion Name")
    private final String potionName;

    @SerializedName("Amplifier")
    private final Integer amplifier;

    @SerializedName("Duration")
    private final Integer duration;

    private transient MobEffect potion;
    
    public PotionGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, String potionName, int amplifier, int duration, String tooltipKey) {
        super(slotType, activator, targets, tooltipKey);
        this.potionName = potionName;
        this.amplifier = amplifier;
        this.duration = duration;
    }
    
    @Override
    public Component getTooltipComponent() {
        MutableComponent tooltip = Component.translatable(this.potion.getDescriptionId());
        int potionLvl = this.amplifier + 1;
        if(potionLvl == 1) return tooltip;
        else if(potionLvl > 1 && potionLvl <= 10) return tooltip.append(" ").append(Component.translatable("enchantment.level." + potionLvl));
        else return tooltip.append(" " + potionLvl);
    }

    @Override
    public void performEffect(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
        if(playerSource != null && effectTarget != null && !playerSource.level().isClientSide()) {
            effectTarget.addEffect(new MobEffectInstance(this.potion, this.duration, this.amplifier));
            if(effectTarget == playerSource) {
                appliedToSelf.computeIfAbsent(playerSource, player -> new HashMap<>())
                        .put(this.potion, new AppliedPotion(this.amplifier, playerSource.level().getGameTime() + this.duration));
            }
        }
    }
    
    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }

    private static final Map<Player, Map<MobEffect, AppliedPotion>> appliedToSelf = new WeakHashMap<>();

    @Override
    public void onUnequip(Player player, ItemStack stack) {
        Map<MobEffect, AppliedPotion> applied = appliedToSelf.get(player);
        if(applied == null) return;
        AppliedPotion record = applied.remove(this.potion);
        if(record == null) return;

        MobEffectInstance active = player.getEffect(this.potion);
        if(active == null || active.getAmplifier() != record.amplifier) return;
        long expectedRemaining = record.endTime - player.level().getGameTime();
        if(Math.abs(active.getDuration() - expectedRemaining) <= 2) {
            player.removeEffect(this.potion);
        }
    }

    private static class AppliedPotion {
        private final int amplifier;
        private final long endTime;

        private AppliedPotion(int amplifier, long endTime) {
            this.amplifier = amplifier;
            this.endTime = endTime;
        }
    }
    
    /**
     * PotionName: Required
     * Amplifier: Required
     * Duration: Required
     */
    @Override
    public boolean validate() {
        if(super.validate()) {
            if(this.potionName == null || this.potionName.isEmpty()) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, potion name null or empty");
            else {
                ResourceLocation id = ResourceLocation.tryParse(this.potionName);
                this.potion = id == null ? null : BuiltInRegistries.MOB_EFFECT.get(id);
                if(this.potion == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, " + this.potionName + ", potion does not exist");
                else if(this.amplifier == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, " + this.potionName + ", amplifier must be defined");
                else if(this.amplifier < 0) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, " + this.potionName + ", amplifier can not be less than 0");
                else if(this.duration == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, " + this.potionName + ", duration must be defined");
                else if(this.duration < 0) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, " + this.potionName + ", duration can not be less than 0");
                else return true;
            }
        }
        return false;
    }
}
