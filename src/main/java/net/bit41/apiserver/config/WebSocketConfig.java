package net.bit41.apiserver.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import net.bit41.apiserver.config.props.AppProps;
import net.bit41.apiserver.controller.websocket.WebSocketTrainHandler;
import net.bit41.apiserver.manager.FileManager;
import net.bit41.apiserver.manager.UnixSocketManager;
import net.bit41.blockintellisense.modelerrorv2.ErrorManager;
import net.bit41.modelcodegenerator.ModelCodeGenerator;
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
    private final ModelCodeGenerator codeMaker;
    private final ErrorManager errorManager;
    private final FileManager fileManager;
    private final UnixSocketManager unixSocketManager;
    private final TaskExecutor taskExecutor;
    private final ObjectMapper jsonMapper;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(
                        new WebSocketTrainHandler(
                                codeMaker,
                                errorManager,
                                fileManager,
                                unixSocketManager,
                                taskExecutor,
                                jsonMapper
                        ),
                        "/v1/ws/train"
                )
                .setAllowedOrigins(appProps.getCors().getOrigins());
    }
}
