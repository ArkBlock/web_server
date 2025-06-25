package net.bit41.apiserver.dto.websocket;

public enum TrainPacketId {
    Init,
    InitAck,

    Progress,

    EndAck,

    ErrorAck
}
