package net.bit41.apiserver.config;

import net.bit41.apiserver.config.props.AppProps;
import net.bit41.apiserver.controller.websocket.WebSocketCodeRunHandler;
import net.bit41.apiserver.manager.FileManager;
import net.bit41.codemaker.CodeManager;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final AppProps appProps;
    private final CodeManager codeManager;
    private final FileManager fileManager;
    private final TaskExecutor taskExecutor;

    public WebSocketConfig(AppProps appProps, CodeManager codeManager, FileManager fileManager, TaskExecutor taskExecutor) {
        this.appProps = appProps;
        this.codeManager = codeManager;
        this.fileManager = fileManager;
        this.taskExecutor = taskExecutor;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(new WebSocketCodeRunHandler(codeManager, fileManager, taskExecutor), "/ws/run")
                .setAllowedOrigins(appProps.getCors().getOrigins());
    }
}
