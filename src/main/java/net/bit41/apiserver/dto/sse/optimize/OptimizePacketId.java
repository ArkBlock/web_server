package net.bit41.apiserver.dto.sse.optimize;

public enum OptimizePacketId {
    Init,
    InitAck,

    ProgressAck,

    EndAck,

    RuntimeErrorAck,
    BlockErrorAck
}
