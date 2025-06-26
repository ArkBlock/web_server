package net.bit41.apiserver.dto.internal;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "id"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = InTrainProgressInitPacket.class, name = "ProgressInit"),
        @JsonSubTypes.Type(value = InTrainProgressBatchPacket.class, name = "ProgressBatch"),
        @JsonSubTypes.Type(value = InTrainProgressEpochPacket.class, name = "ProgressEpoch"),

        @JsonSubTypes.Type(value = InTrainEndPacket.class, name = "End")
})
public interface InTrainPacket {
    InTrainPacketId getId();
}
