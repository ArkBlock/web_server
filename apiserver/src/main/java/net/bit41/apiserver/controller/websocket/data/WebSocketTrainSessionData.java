package net.bit41.apiserver.controller.websocket.data;

import net.bit41.apiserver.task.ContainerRunner;

public class WebSocketTrainSessionData extends AbstractWebSocketSessionData {
    public WebSocketTrainSessionData(long startTime, ContainerRunner runner) {
        super(startTime, runner);
    }
}
