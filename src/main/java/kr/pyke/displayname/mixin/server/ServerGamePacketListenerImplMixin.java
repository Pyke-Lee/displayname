package kr.pyke.displayname.mixin.server;

import kr.pyke.displayname.data.DisplayNameData;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Objects;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
    @Shadow public ServerPlayer player;

    @ModifyArg(method = "broadcastChatMessage", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;broadcastChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/chat/ChatType$Bound;)V"), index = 2)
    private ChatType.Bound injectDisplayNameToChat(ChatType.Bound bound) {
        DisplayNameData data = DisplayNameData.getServerState(Objects.requireNonNull(this.player.level().getServer()));
        String displayName = data.getDisplayName(this.player.getUUID());

        if (displayName == null || displayName.isEmpty()) { return bound; }

        return ChatType.bind(ChatType.CHAT, this.player.level().registryAccess(), Component.literal(displayName));
    }
}
