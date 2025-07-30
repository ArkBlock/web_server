package net.bit41.apiserver.controller.websocket.data;

import lombok.Getter;
import lombok.Setter;
import net.bit41.apiserver.task.CodeRunner;

import java.util.concurrent.CompletableFuture;

@Getter
@Setter
public class WebSocketOptimizeSessionData extends AbstractWebSocketSessionData {
    private CompletableFuture<Void> keepAliveTask;

    public WebSocketOptimizeSessionData(long startTime, CodeRunner runner) {
        super(startTime, runner);
    }
}
