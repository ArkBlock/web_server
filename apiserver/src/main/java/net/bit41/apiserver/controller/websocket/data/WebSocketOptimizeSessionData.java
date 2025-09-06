package net.bit41.apiserver.controller.websocket.data;

import lombok.Getter;
import lombok.Setter;
import net.bit41.apiserver.task.ContainerRunner;

import java.util.concurrent.CompletableFuture;

@Getter
@Setter
public class WebSocketOptimizeSessionData extends AbstractWebSocketSessionData {
    private CompletableFuture<Void> keepAliveTask;

    public WebSocketOptimizeSessionData(long startTime, ContainerRunner runner) {
        super(startTime, runner);
    }
}
