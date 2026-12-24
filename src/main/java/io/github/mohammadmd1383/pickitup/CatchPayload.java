package io.github.mohammadmd1383.pickitup;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Sent by the client when the catch key is pressed. */
public record CatchPayload() implements CustomPacketPayload {
	public static final CatchPayload INSTANCE = new CatchPayload();
	public static final CustomPacketPayload.Type<CatchPayload> TYPE = new CustomPacketPayload.Type<>(PickItUp.id("catch"));
	public static final StreamCodec<RegistryFriendlyByteBuf, CatchPayload> CODEC = StreamCodec.unit(INSTANCE);

	@Override
	public Type<CatchPayload> type() {
		return TYPE;
	}
}
