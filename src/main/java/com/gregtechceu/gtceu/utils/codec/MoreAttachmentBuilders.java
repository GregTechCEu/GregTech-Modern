package com.gregtechceu.gtceu.utils.codec;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.attachment.AttachmentSyncHandler;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.common.util.INBTSerializable;

import org.jetbrains.annotations.Nullable;

import java.util.function.Function;
import java.util.function.Supplier;

public class MoreAttachmentBuilders {

    /**
     * Create a builder for an attachment type that uses {@link INBTSerializable} for
     * serialization and {@link ISyncableAttachment} for networking.
     * Other kinds of serialization can be implemented using {@link AttachmentType#builder(Supplier)} and
     * {@link AttachmentType.Builder#serialize(IAttachmentSerializer)}.
     *
     * <p>
     * See {@link #serializableAndNetworkable(Function)} for attachments that want to capture a reference to their holder.
     */
    public static <S extends Tag,
            T extends INBTSerializable<S> & ISyncableAttachment> AttachmentType.Builder<T> serializableAndNetworkable(Supplier<T> defaultValueSupplier) {
        return serializableAndNetworkable(holder -> defaultValueSupplier.get());
    }

    /**
     * Create a builder for an attachment type that uses {@link INBTSerializable} for
     * serialization and {@link ISyncableAttachment} for networking.
     * Other kinds of serialization can be implemented using {@link AttachmentType#builder(Supplier)} and
     * {@link AttachmentType.Builder#serialize(IAttachmentSerializer)}.
     *
     * <p>
     * This overload allows capturing a reference to the {@link IAttachmentHolder} for the attachment.
     * To obtain a specific subtype, the holder can be cast.
     * If the holder is of the wrong type, the constructor should throw an exception.
     * See {@link AttachmentType#serializable(Supplier)} for an overload that does not capture the holder.
     */
    public static <S extends Tag,
            T extends INBTSerializable<S> & ISyncableAttachment> AttachmentType.Builder<T> serializableAndNetworkable(Function<IAttachmentHolder, T> defaultValueConstructor) {
        return AttachmentType.builder(defaultValueConstructor).serialize(new IAttachmentSerializer<S, T>() {

            @Override
            public T read(IAttachmentHolder holder, S tag, HolderLookup.Provider provider) {
                var ret = defaultValueConstructor.apply(holder);
                ret.deserializeNBT(provider, tag);
                return ret;
            }

            @Nullable
            @Override
            public S write(T attachment, HolderLookup.Provider provider) {
                return attachment.serializeNBT(provider);
            }
        }).sync(new AttachmentSyncHandler<>() {

            @Override
            public void write(RegistryFriendlyByteBuf buf, T attachment, boolean initialSync) {
                attachment.write(buf, initialSync);
            }

            @Override
            public @Nullable T read(IAttachmentHolder holder, RegistryFriendlyByteBuf buf, @Nullable T previousValue) {
                T value = previousValue;
                if (value == null) {
                    value = defaultValueConstructor.apply(holder);
                }
                boolean keep = value.read(buf);
                if (keep) return value;
                else return null;
            }
        });
    }
}
