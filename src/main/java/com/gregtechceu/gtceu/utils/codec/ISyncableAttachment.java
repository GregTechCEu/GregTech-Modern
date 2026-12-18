package com.gregtechceu.gtceu.utils.codec;

import net.minecraft.network.RegistryFriendlyByteBuf;

import java.util.function.Function;

/**
 * A version of {@link net.neoforged.neoforge.attachment.AttachmentSyncHandler} that can be implemented on the attachment itself.
 *
 * <p> Note: To use this, you must use {@link MoreAttachmentBuilders#serializableAndNetworkable(Function)} to create your attachment type.
 */
public interface ISyncableAttachment {

    /**
     * Writes attachment data to a buffer.
     *
     * <p>If {@code initialSync} is {@code true},
     * the data should be written in full because the client does not have any previous data.
     *
     * <p>If {@code initialSync} is {@code false},
     * the client already received a previous version of the data.
     * In this case, this method is only called once for the attachment,
     * and the resulting data is broadcast to all relevant players.
     *
     * <p>If nothing is written to the buffer, nothing is sent to the client at all,
     * and {@link #read} will not be called on the client side.
     */
    void write(RegistryFriendlyByteBuf buf, boolean initialSync);

    /**
     * Reads attachment data on the client side.
     *
     * @return              {@code true} if the attachment should be kept and {@code false} if it should be removed
     */
    boolean read(RegistryFriendlyByteBuf buf);
}
