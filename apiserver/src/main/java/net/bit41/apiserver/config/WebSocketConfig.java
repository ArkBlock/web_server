package net.bit41.apiserver.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import net.bit41.apiserver.config.props.AppProps;
import net.bit41.apiserver.controller.websocket.WebSocketOptimizeHandler;
import net.bit41.apiserver.controller.websocket.WebSocketTrainHandler;
import net.bit41.apiserver.manager.FileManager;
import net.bit41.apiserver.manager.UnixSocketManager;
import net.bit41.apiserver.repository.DatasetRepository;
import net.bit41.arkmanager.ArkManager;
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
    private final ArkManager arkManager;
    private final FileManager fileManager;
    private final UnixSocketManager unixSocketManager;
    private final TaskExecutor taskExecutor;
    private final ObjectMapper jsonMapper;
    private final DatasetRepository datasetRepository;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(
                        new WebSocketTrainHandler(
                                appProps,
                                arkManager,
                                fileManager,
                                unixSocketManager,
                                taskExecutor,
                                jsonMapper,
                                datasetRepository
                        ),
                        "/v1/ws/train"
                )
                .setAllowedOrigins(appProps.getCors().getOrigins());

        registry.addHandler(
                        new WebSocketOptimizeHandler(
                                appProps,
                                arkManager,
                                fileManager,
                                unixSocketManager,
                                taskExecutor,
                                jsonMapper,
                                datasetRepository
                        ),
                        "/v1/ws/optimize"
                )
                .setAllowedOrigins(appProps.getCors().getOrigins());
    }
}
