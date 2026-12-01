package socketedstandardexpansion.common.socket.gem.effect.activatable;

import com.google.gson.annotations.SerializedName;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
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

    private transient Potion potion;
    
    public PotionGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, String potionName, int amplifier, int duration, String tooltipKey) {
        super(slotType, activator, targets, tooltipKey);
        this.potionName = potionName;
        this.amplifier = amplifier;
        this.duration = duration;
    }
    
    @Override
    public ITextComponent getTooltipComponent() {
        ITextComponent tooltip = new TextComponentTranslation(this.potion.getName());
        int potionLvl = this.amplifier + 1;
        if(potionLvl == 1) return tooltip;
        else if(potionLvl > 1 && potionLvl <= 10) return tooltip.appendText(" ").appendSibling(new TextComponentTranslation("enchantment.level." + potionLvl));
        else return tooltip.appendText(" " + potionLvl);
    }

    @Override
    public void performEffect(@Nullable IEffectCallback callback, EntityPlayer playerSource, EntityLivingBase effectTarget) {
        if(playerSource != null && effectTarget != null && !playerSource.world.isRemote) {
            effectTarget.addPotionEffect(new PotionEffect(this.potion, this.duration, this.amplifier));
            if(effectTarget == playerSource) {
                appliedToSelf.computeIfAbsent(playerSource, player -> new HashMap<>())
                        .put(this.potion, new AppliedPotion(this.amplifier, playerSource.world.getTotalWorldTime() + this.duration));
            }
        }
    }
    
    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }

    private static final Map<EntityPlayer, Map<Potion, AppliedPotion>> appliedToSelf = new WeakHashMap<>();

    @Override
    public void onUnequip(EntityPlayer player, ItemStack stack) {
        Map<Potion, AppliedPotion> applied = appliedToSelf.get(player);
        if(applied == null) return;
        AppliedPotion record = applied.remove(this.potion);
        if(record == null) return;

        PotionEffect active = player.getActivePotionEffect(this.potion);
        if(active == null || active.getAmplifier() != record.amplifier) return;
        long expectedRemaining = record.endTime - player.world.getTotalWorldTime();
        if(Math.abs(active.getDuration() - expectedRemaining) <= 2) {
            player.removePotionEffect(this.potion);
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
                this.potion = Potion.getPotionFromResourceLocation(this.potionName);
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
