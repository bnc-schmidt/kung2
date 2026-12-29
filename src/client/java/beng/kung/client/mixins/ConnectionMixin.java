package beng.kung.client.mixins;

import beng.kung.client.ServerTicks;
import beng.kung.client.features.foraging.BeaconSolver;
import beng.kung.client.features.util.performanceOverlay.PerformanceTracker;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Connection.class)
public class ConnectionMixin {
    @Inject(at = @At("HEAD"), method = "channelRead0", remap = false)
    private void channelRead0(ChannelHandlerContext context, Packet<?> packet, CallbackInfo info) {
        if (packet instanceof ClientboundPingPacket) {
            ServerTicks.onTick();
        } else if (packet instanceof ClientboundPongResponsePacket pongResponsePacket) {
            PerformanceTracker.pingResponse(pongResponsePacket.time());
        } else if (packet instanceof ClientboundSoundPacket soundPacket) {
            BeaconSolver.recieveSound(soundPacket);
        }
    }
}
