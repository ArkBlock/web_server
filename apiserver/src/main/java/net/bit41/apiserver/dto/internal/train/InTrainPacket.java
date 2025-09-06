package net.bit41.apiserver.dto.internal.train;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "id"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = InTrainProgressInitPacket.class, name = "PROGRESS_INIT"),
        @JsonSubTypes.Type(value = InTrainProgressBatchPacket.class, name = "PROGRESS_BATCH"),
        @JsonSubTypes.Type(value = InTrainProgressEpochPacket.class, name = "PROGRESS_EPOCH"),

        @JsonSubTypes.Type(value = InTrainEndPacket.class, name = "END")
})
public interface InTrainPacket {
    InTrainPacketId getId();
}
