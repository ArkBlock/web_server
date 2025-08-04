package net.bit41.apiserver.dto.websocket.optimize;

public enum OptimizePacketId {
    Init,
    InitAck,

    ProgressAck,

    EndAck,

    RuntimeErrorAck,
    BlockErrorAck
}
