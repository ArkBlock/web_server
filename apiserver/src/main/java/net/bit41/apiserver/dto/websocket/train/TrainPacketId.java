package net.bit41.apiserver.dto.websocket.train;

public enum TrainPacketId {
    Init,
    InitAck,

    ProgressAck,

    EndAck,

    TestInit,
    TestInitAck,
    TestProgressAck,
    TestEndAck,

    RuntimeErrorAck,
    BlockErrorAck
}
