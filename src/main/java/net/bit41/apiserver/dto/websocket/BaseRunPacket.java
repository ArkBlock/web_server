package net.bit41.apiserver.dto.websocket;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "id"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = RunInitPacket.class, name = "Init"),
        @JsonSubTypes.Type(value = RunInitAckPacket.class, name = "InitAck"),

        @JsonSubTypes.Type(value = RunEndAckPacket.class, name = "EndAck")
})
public interface BaseRunPacket {
    RunPacketId getId();
}
