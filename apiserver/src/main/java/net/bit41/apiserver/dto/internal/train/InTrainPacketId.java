package net.bit41.apiserver.dto.internal.train;

public enum InTrainPacketId {
    Init,

    ProgressInit,
    ProgressBatch,
    ProgressEpoch,

    End,

    TestInit,
    TestProgress,
    TestEnd
}
