package socketedstandardexpansion.forge.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import socketed.api.socket.gem.effect.activatable.callback.CancelEventCallback;
import socketed.api.socket.gem.effect.activatable.callback.DamageCallback;
import socketedstandardexpansion.common.SocketedStandardExpansionHooks;
import socketedstandardexpansion.common.socket.gem.effect.activatable.callback.BlockBreakCallback;
import socketedstandardexpansion.common.socket.gem.effect.activatable.callback.CriticalHitCallback;
import socketedstandardexpansion.common.socket.gem.effect.activatable.callback.FishingCallback;

public class SocketedStandardExpansionForgeEvents {

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingAttack(LivingAttackEvent event) {
        DamageCallback callback = new DamageCallback(event.getEntity(), event.getSource(), event.getAmount(), false, event.isCanceled());
        SocketedStandardExpansionHooks.onLivingAttacked(callback);
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingHurt(LivingHurtEvent event) {
        DamageCallback callback = new DamageCallback(event.getEntity(), event.getSource(), event.getAmount(), true, event.isCanceled());
        SocketedStandardExpansionHooks.onLivingHurt(callback);
        event.setAmount(callback.getAmount());
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingDamage(LivingDamageEvent event) {
        DamageCallback callback = new DamageCallback(event.getEntity(), event.getSource(), event.getAmount(), true, event.isCanceled());
        SocketedStandardExpansionHooks.onLivingDamaged(callback);
        event.setAmount(callback.getAmount());
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if(!(event.getLevel() instanceof Level)) return;
        BlockBreakCallback callback = new BlockBreakCallback(event.getPlayer(), (Level)event.getLevel(), event.getPos(), event.getState(), event.isCanceled());
        SocketedStandardExpansionHooks.onBlockBreak(callback);
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onCriticalHit(CriticalHitEvent event) {
        if(!(event.getTarget() instanceof LivingEntity)) return;
        Boolean forced = event.getResult() == Event.Result.ALLOW ? Boolean.TRUE : event.getResult() == Event.Result.DENY ? Boolean.FALSE : null;
        CriticalHitCallback callback = new CriticalHitCallback(event.getEntity(), (LivingEntity)event.getTarget(), event.isVanillaCritical(), event.getOldDamageModifier(), event.getDamageModifier(), forced);
        SocketedStandardExpansionHooks.onCriticalHit(callback);
        event.setDamageModifier(callback.getDamageModifier());
        Boolean result = callback.getForcedCritical();
        event.setResult(result == null ? Event.Result.DEFAULT : result ? Event.Result.ALLOW : Event.Result.DENY);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingFall(LivingFallEvent event) {
        if(!(event.getEntity() instanceof Player)) return;
        CancelEventCallback callback = new CancelEventCallback(event.isCanceled());
        SocketedStandardExpansionHooks.onPlayerFall((Player)event.getEntity(), event.getDistance(), callback);
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onItemFished(ItemFishedEvent event) {
        FishingCallback callback = new FishingCallback(event.getEntity(), event.getHookEntity(), event.isCanceled());
        SocketedStandardExpansionHooks.onItemFished(callback);
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent
    public static void onLivingJump(LivingEvent.LivingJumpEvent event) {
        if(event.getEntity() instanceof Player) SocketedStandardExpansionHooks.onPlayerJump((Player)event.getEntity());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onArrowLoose(ArrowLooseEvent event) {
        CancelEventCallback callback = new CancelEventCallback(event.isCanceled());
        SocketedStandardExpansionHooks.onArrowLoose(event.getEntity(), event.getBow(), event.getCharge(), event.hasAmmo(), callback);
        setCanceled(event, callback.isCancelled());
    }

    private static void setCanceled(Event event, boolean canceled) {
        if(event.isCancelable()) event.setCanceled(canceled);
    }
}
