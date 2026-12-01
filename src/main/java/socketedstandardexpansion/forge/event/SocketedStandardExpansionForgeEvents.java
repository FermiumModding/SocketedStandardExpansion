package socketedstandardexpansion.forge.event;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import socketed.api.socket.gem.effect.activatable.callback.CancelEventCallback;
import socketed.api.socket.gem.effect.activatable.callback.DamageCallback;
import socketedstandardexpansion.SocketedStandardExpansionCommon;
import socketedstandardexpansion.common.SocketedStandardExpansionHooks;
import socketedstandardexpansion.common.socket.gem.effect.activatable.callback.BlockBreakCallback;
import socketedstandardexpansion.common.socket.gem.effect.activatable.callback.CriticalHitCallback;
import socketedstandardexpansion.common.socket.gem.effect.activatable.callback.FishingCallback;

@Mod.EventBusSubscriber(modid = SocketedStandardExpansionCommon.MODID)
public class SocketedStandardExpansionForgeEvents {

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingAttack(LivingAttackEvent event) {
        DamageCallback callback = new DamageCallback(event.getEntityLiving(), event.getSource(), event.getAmount(), false, event.isCanceled());
        SocketedStandardExpansionHooks.onLivingAttacked(callback);
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingHurt(LivingHurtEvent event) {
        DamageCallback callback = new DamageCallback(event.getEntityLiving(), event.getSource(), event.getAmount(), true, event.isCanceled());
        SocketedStandardExpansionHooks.onLivingHurt(callback);
        event.setAmount(callback.getAmount());
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingDamage(LivingDamageEvent event) {
        DamageCallback callback = new DamageCallback(event.getEntityLiving(), event.getSource(), event.getAmount(), true, event.isCanceled());
        SocketedStandardExpansionHooks.onLivingDamaged(callback);
        event.setAmount(callback.getAmount());
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        BlockBreakCallback callback = new BlockBreakCallback(event.getPlayer(), event.getWorld(), event.getPos(), event.getState(), event.isCanceled());
        SocketedStandardExpansionHooks.onBlockBreak(callback);
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onCriticalHit(CriticalHitEvent event) {
        if(!(event.getTarget() instanceof EntityLivingBase)) return;
        Boolean forced = event.getResult() == Event.Result.ALLOW ? Boolean.TRUE : event.getResult() == Event.Result.DENY ? Boolean.FALSE : null;
        CriticalHitCallback callback = new CriticalHitCallback(event.getEntityPlayer(), (EntityLivingBase)event.getTarget(), event.isVanillaCritical(), event.getOldDamageModifier(), event.getDamageModifier(), forced);
        SocketedStandardExpansionHooks.onCriticalHit(callback);
        event.setDamageModifier(callback.getDamageModifier());
        Boolean result = callback.getForcedCritical();
        event.setResult(result == null ? Event.Result.DEFAULT : result ? Event.Result.ALLOW : Event.Result.DENY);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingFall(LivingFallEvent event) {
        if(!(event.getEntityLiving() instanceof EntityPlayer)) return;
        CancelEventCallback callback = new CancelEventCallback(event.isCanceled());
        SocketedStandardExpansionHooks.onPlayerFall((EntityPlayer)event.getEntityLiving(), event.getDistance(), callback);
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onItemFished(ItemFishedEvent event) {
        FishingCallback callback = new FishingCallback(event.getEntityPlayer(), event.getHookEntity(), event.isCanceled());
        SocketedStandardExpansionHooks.onItemFished(callback);
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent
    public static void onLivingJump(LivingEvent.LivingJumpEvent event) {
        if(event.getEntityLiving() instanceof EntityPlayer) SocketedStandardExpansionHooks.onPlayerJump((EntityPlayer)event.getEntityLiving());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onArrowLoose(ArrowLooseEvent event) {
        CancelEventCallback callback = new CancelEventCallback(event.isCanceled());
        SocketedStandardExpansionHooks.onArrowLoose(event.getEntityPlayer(), event.getBow(), event.getCharge(), event.hasAmmo(), callback);
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent
    public static void onSetAttackTarget(LivingSetAttackTargetEvent event) {
        if(!(event.getTarget() instanceof EntityPlayer)) return;
        SocketedStandardExpansionHooks.onPlayerTargeted((EntityPlayer)event.getTarget(), event.getEntityLiving());
    }

    private static void setCanceled(Event event, boolean canceled) {
        if(event.isCancelable()) event.setCanceled(canceled);
    }
}
