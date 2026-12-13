package com.terrabrasilis.elemento;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/** Elemento dado a uma peça de equipamento por uma gema (infusão na mesa de ferraria). */
public enum Element implements StringRepresentable {
    FIRE("fire"),
    WATER("water"),
    MATA("mata"),
    AIR("air");

    public static final Codec<Element> CODEC = StringRepresentable.fromEnum(Element::values);
    public static final StreamCodec<ByteBuf, Element> STREAM_CODEC =
            ByteBufCodecs.idMapper(i -> values()[i], Element::ordinal);

    private final String name;

    Element(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    /** Chave de tradução do sufixo do elemento (ex.: "Ígnea"). */
    public String suffixKey() {
        return "element.terrabrasilis." + name;
    }
}
