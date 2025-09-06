package net.bit41.apiserver.dto.websocket.optimize;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "id"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = OptimizeInitPacket.class, name = "Init"),
        @JsonSubTypes.Type(value = OptimizeInitAckPacket.class, name = "InitAck"),

        @JsonSubTypes.Type(value = OptimizeEndAckPacket.class, name = "EndAck"),

        @JsonSubTypes.Type(value = OptimizeRuntimeErrorAckPacket.class, name = "RuntimeErrorAck"),
        @JsonSubTypes.Type(value = OptimizeBlockErrorAckPacket.class, name = "BlockErrorAck")
})
public interface OptimizePacket {
    OptimizePacketId getId();
}
