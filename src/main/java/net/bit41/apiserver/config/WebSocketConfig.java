package net.bit41.apiserver.config;

import lombok.RequiredArgsConstructor;
import net.bit41.apiserver.config.props.AppProps;
import net.bit41.apiserver.controller.websocket.WebSocketTrainHandler;
import net.bit41.apiserver.manager.FileManager;
import net.bit41.apiserver.manager.UnixSocketManager;
import net.bit41.codemaker.CodeManager;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final AppProps appProps;
    private final CodeManager codeManager;
    private final FileManager fileManager;
    private final UnixSocketManager unixSocketManager;
    private final TaskExecutor taskExecutor;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(
                        new WebSocketTrainHandler(codeManager, fileManager, unixSocketManager, taskExecutor),
                        "/ws/train"
                )
                .setAllowedOrigins(appProps.getCors().getOrigins());
    }
}
