package net.bit41.apiserver.controller.websocket;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.testcontainers.containers.Container;

import java.util.concurrent.CompletableFuture;

@Getter
@Setter
@RequiredArgsConstructor
public class WebSocketSessionData {
    private final long startTime;

    private CompletableFuture<Container.ExecResult> runTask;
    private CompletableFuture<Void> runSockTask;
}
