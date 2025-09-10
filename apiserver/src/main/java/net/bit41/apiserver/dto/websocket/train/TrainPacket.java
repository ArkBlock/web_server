package net.bit41.apiserver.dto.websocket.train;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "id"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = TrainInitPacket.class, name = "Init"),
        @JsonSubTypes.Type(value = TrainInitAckPacket.class, name = "InitAck"),

        @JsonSubTypes.Type(value = TrainProgressAckPacket.class, name = "ProgressAck"),

        @JsonSubTypes.Type(value = TrainEndAckPacket.class, name = "EndAck"),

        @JsonSubTypes.Type(value = TrainTestInitPacket.class, name = "TestInit"),
        @JsonSubTypes.Type(value = TrainTestInitAckPacket.class, name = "TestInitAck"),
        @JsonSubTypes.Type(value = TrainTestProgressAckPacket.class, name = "TestProgressAck"),
        @JsonSubTypes.Type(value = TrainTestEndAckPacket.class, name = "TestEndAck"),

        @JsonSubTypes.Type(value = TrainRuntimeErrorAckPacket.class, name = "RuntimeErrorAck"),
        @JsonSubTypes.Type(value = TrainBlockErrorAckPacket.class, name = "BlockErrorAck")
})
public interface TrainPacket {
    TrainPacketId getId();
}
