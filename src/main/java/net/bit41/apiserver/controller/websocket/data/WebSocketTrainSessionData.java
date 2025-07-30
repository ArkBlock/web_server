package net.bit41.apiserver.controller.websocket.data;

import net.bit41.apiserver.task.CodeRunner;

public class WebSocketTrainSessionData extends AbstractWebSocketSessionData {
    public WebSocketTrainSessionData(long startTime, CodeRunner runner) {
        super(startTime, runner);
    }
}
