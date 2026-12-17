package net.UnbridledAnger.CyberneticsSmasherStyle.network.payload;

import net.UnbridledAnger.CyberneticsSmasherStyle.SmasherStyle;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record OpenMentalComputationalOffloaderPayload() implements CustomPacketPayload {
    public static final Type<OpenMentalComputationalOffloaderPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SmasherStyle.MODID, "open_mental_computational_offloader"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenMentalComputationalOffloaderPayload> STREAM_CODEC =
            StreamCodec.unit(new OpenMentalComputationalOffloaderPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
