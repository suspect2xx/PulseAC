package dev.pulseac;

import dev.pulseac.checks.CheckManager;
import dev.pulseac.command.GuardCommands;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PulseACMod implements ModInitializer {
    public static final String MOD_ID = "pulseac";
    public static final Logger LOGGER = LoggerFactory.getLogger("pulseac");
    public static CheckManager CHECK_MANAGER;

    @Override
    public void onInitialize() {
        GuardConfig config = GuardConfig.load();
        CHECK_MANAGER = new CheckManager(config);

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                GuardCommands.register(dispatcher, CHECK_MANAGER));

        ServerTickEvents.END_SERVER_TICK.register(server -> CHECK_MANAGER.tickServer(server));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                CHECK_MANAGER.getState(handler.player).grantTeleportExemption(80));

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                CHECK_MANAGER.removeState(handler.player.getUuid()));

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (!world.isClient() && player instanceof ServerPlayerEntity serverPlayer) {
                ItemStack stack = player.getStackInHand(hand);
                PlayerState state = CHECK_MANAGER.getState(serverPlayer);
                if (stack.isOf(Items.WIND_CHARGE)) {
                    state.grantVelocityExemption(45);
                } else if (stack.isOf(Items.FIREWORK_ROCKET) && serverPlayer.isGliding()) {
                    state.grantElytraExemption(60);
                } else if (stack.isOf(Items.ENDER_PEARL)) {
                    state.grantTeleportExemption(20);
                }
            }
            return ActionResult.PASS;
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient() && player instanceof ServerPlayerEntity serverPlayer) {
                CHECK_MANAGER.onAttack(serverPlayer, entity);
                if (serverPlayer.getMainHandStack().isOf(Items.MACE)) {
                    CHECK_MANAGER.getState(serverPlayer).grantVelocityExemption(35);
                }
                if (entity instanceof ServerPlayerEntity victim) {
                    PlayerState victimState = CHECK_MANAGER.getState(victim);
                    victimState.grantVelocityExemption(25);
                    victimState.pendingKbTicks = 5;
                    victimState.maxHorizSinceKb = 0.0;
                }
            }
            return ActionResult.PASS;
        });

        LOGGER.info("pulseac initialized with {} checks.", CHECK_MANAGER.getChecks().size());
    }
}
