package net.bit41.apiserver.config;

import net.bit41.apiserver.config.props.AppProps;
import net.bit41.apiserver.controller.websocket.WebSocketCodeRunHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final AppProps appProps;

    public WebSocketConfig(AppProps appProps) {
        this.appProps = appProps;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(new WebSocketCodeRunHandler(), "/ws/run")
                .setAllowedOrigins(appProps.getCors().getOrigins());
    }
}
