package net.bit41.apiserver.dto.websocket;

public enum TrainPacketId {
    Init,
    InitAck,

    ProgressAck,

    EndAck,

    RuntimeErrorAck,
    BlockErrorAck
}
