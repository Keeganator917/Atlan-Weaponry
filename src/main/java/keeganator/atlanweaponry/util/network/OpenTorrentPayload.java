package keeganator.atlanweaponry.util.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record OpenTorrentPayload() implements CustomPacketPayload {

    public static final Type<OpenTorrentPayload> ID =
            new Type<>(Identifier.fromNamespaceAndPath("atlanweaponry", "open_torrent"));

    public static final StreamCodec<FriendlyByteBuf, OpenTorrentPayload> CODEC =
            StreamCodec.unit(new OpenTorrentPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}