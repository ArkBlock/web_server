package net.bit41.apiserver.controller.websocket.data;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.bit41.apiserver.task.ContainerRunner;
import org.testcontainers.containers.Container;

import java.util.concurrent.CompletableFuture;

@Getter
@Setter
@RequiredArgsConstructor
public abstract class AbstractWebSocketSessionData {
    private final long startTime;
    private final ContainerRunner runner;

    private CompletableFuture<Container.ExecResult> runTask;
    private CompletableFuture<Void> runSockTask;
}
