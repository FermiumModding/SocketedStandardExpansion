package socketedstandardexpansion.common.socket.gem.effect;

import com.google.gson.annotations.SerializedName;
import net.minecraft.network.chat.Component;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.ItemStack;
import socketed.api.common.socketable.SocketableHandler;
import socketed.api.common.socketable.ISocketable;
import socketed.api.util.SocketedUtil;
import socketed.api.socket.gem.effect.GenericGemEffect;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;

public class PlusEnchantmentGemEffect extends GenericGemEffect {
    
    public static final String TYPE_NAME = "Enchantment";

    @SerializedName("Enchantment Name")
    private final String enchantmentName;

    @SerializedName("Amount")
    private final Integer amount;

    private transient Enchantment enchantment = null;

    public PlusEnchantmentGemEffect(ISlotType slotType, String enchantmentName, int amount) {
        super(slotType);
        this.enchantmentName = enchantmentName;
        this.amount = amount;
    }

    @Nullable
    public Enchantment getEnchantment() {
        return this.enchantment;
    }

    public int getAmount() {
        return this.amount;
    }
    
    public static int getModifiedLevel(Enchantment enchantment, int level, ItemStack stack) {
        if(level <= 0) return level;
        ISocketable sockets = SocketableHandler.get(stack);
        if(sockets == null) return level;

        int addedAmount = SocketedUtil.filterForEffectType(sockets.getAllPossibleEffects(), PlusEnchantmentGemEffect.class)
                .filter(effect -> enchantment.equals(effect.getEnchantment()))
                .mapToInt(PlusEnchantmentGemEffect::getAmount)
                .sum();

        //No clamping above
        return Math.max(level + addedAmount, enchantment.getMinLevel());
    }

    @Override
    public Component getTooltip(boolean onItem) {
        return Component.translatable("socketed.tooltip.effect.plusenchantment", this.amount, Component.translatable(this.enchantment.getDescriptionId()));
    }

    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }

    /**
     * Enchantment Name: Required, modid:enchname
     * Amount: Required, any integer
     */
    @Override
    public boolean validate() {
        if(super.validate()) {
            if(this.enchantmentName == null || this.enchantmentName.isEmpty()) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, enchantment name null or empty");
            else {
                ResourceLocation id = ResourceLocation.tryParse(this.enchantmentName);
                this.enchantment = id == null ? null : BuiltInRegistries.ENCHANTMENT.get(id);
                if(this.enchantment == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, " + this.enchantmentName + " enchantment does not exist");
                else if (this.amount == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, " + this.enchantmentName + ", amount invalid");
                else return true;
            }
        }
        return false;
    }
}