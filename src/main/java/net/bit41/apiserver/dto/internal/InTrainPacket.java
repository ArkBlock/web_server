package net.bit41.apiserver.dto.internal;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "id"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = InTrainProgressPacket.class, name = "Progress"),
        @JsonSubTypes.Type(value = InTrainEndPacket.class, name = "End")
})
public interface InTrainPacket {
    InTrainPacketId getId();
}
