package dev.pulseac.mixin;

import dev.pulseac.PulseACMod;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class ServerPlayNetworkHandlerMixin {
    @Shadow
    public ServerPlayerEntity player;

    @Inject(method = "onPlayerMove", at = @At("HEAD"))
    private void pulseac$onPlayerMove(PlayerMoveC2SPacket packet, CallbackInfo ci) {
        if (PulseACMod.CHECK_MANAGER == null || player == null) return;
        Vec3d from = player.getPos();
        double toX = packet.getX(from.x);
        double toY = packet.getY(from.y);
        double toZ = packet.getZ(from.z);
        float yaw = packet.getYaw(player.getYaw());
        float pitch = packet.getPitch(player.getPitch());
        boolean onGround = packet.isOnGround();

        PulseACMod.CHECK_MANAGER.onMove(player, from, new Vec3d(toX, toY, toZ), yaw, pitch, onGround);
    }
}
