package socketedstandardexpansion.common.socket.gem.effect.activatable;

import com.google.gson.annotations.SerializedName;
import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.MinecraftServer;
import net.minecraft.commands.CommandSourceStack;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;
import java.util.List;
import java.util.regex.Pattern;

public class ExecuteCommandGemEffect extends ActivatableGemEffect {
    public static final String TYPE_NAME = "Execute Command";

    private static final Pattern UNSAFE_NAME_CHARACTERS = Pattern.compile("[^\\p{L}\\p{N}_-]");

    @SerializedName("Command")
    private final String command;

    protected ExecuteCommandGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, String tooltipKey, String command) {
        super(slotType, activator, targets, tooltipKey);
        this.command = command;
    }

    @Override
    public Component getTooltipComponent() {
        return Component.translatable("socketed.tooltip.effect.executecommand", this.command);
    }

    @Override
    public void performEffect(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
        if(playerSource.level().isClientSide()) return;

        String actualCommand = this.command
                .replace("%playerName%", sanitizeName(playerSource.getName().getString()))
                .replace("%playerUUID%", playerSource.getUUID().toString())
                .replace("%playerX%", ""+playerSource.blockPosition().getX())
                .replace("%playerY%", ""+playerSource.blockPosition().getY())
                .replace("%playerZ%", ""+playerSource.blockPosition().getZ())
                .replace("%playerPos%", playerSource.blockPosition().getX() + " " + playerSource.blockPosition().getY() + " " + playerSource.blockPosition().getZ())
                .replace("%targetName%", sanitizeName(effectTarget.getName().getString()))
                .replace("%targetUUID%", effectTarget.getUUID().toString())
                .replace("%targetX%", ""+effectTarget.blockPosition().getX())
                .replace("%targetY%", ""+effectTarget.blockPosition().getY())
                .replace("%targetZ%", ""+effectTarget.blockPosition().getZ())
                .replace("%targetPos%", effectTarget.blockPosition().getX() + " " + effectTarget.blockPosition().getY() + " " + effectTarget.blockPosition().getZ());

        MinecraftServer server = playerSource.getServer();
        if(server == null) return;
        //Full permissions without sending command feedback
        CommandSourceStack source = playerSource.createCommandSourceStack().withPermission(4).withSuppressedOutput();
        server.getCommands().performPrefixedCommand(source, actualCommand);
    }

    /**
     * Commands run with server permissions and entity names can be set by players, such as with name tags
     * Only keeps characters that can't add arguments, selectors, or nbt to a command
     */
    private static String sanitizeName(String name) {
        return UNSAFE_NAME_CHARACTERS.matcher(name).replaceAll("");
    }

    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }

    /**
     * Command: Required
     */
    @Override
    public boolean validate() {
        if(super.validate()) {
            if(this.command == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, command must be defined");
            else if(this.command.isEmpty()) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, command can't be empty");
            else return true;
        }
        return false;
    }

}
