package net.bit41.apiserver.dto.internal.optimize;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "id"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = InOptimizeInitPacket.class, name = "INIT"),

        @JsonSubTypes.Type(value = InOptimizeEndPacket.class, name = "END")
})
public interface InOptimizePacket {
    InOptimizePacketId getId();
}
