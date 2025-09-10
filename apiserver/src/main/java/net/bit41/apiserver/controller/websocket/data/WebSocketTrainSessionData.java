package net.bit41.apiserver.controller.websocket.data;

import lombok.Getter;
import lombok.Setter;
import net.bit41.apiserver.task.ContainerRunner;
import net.bit41.blockdata.modelcode.ModelCode;

@Getter
@Setter
public class WebSocketTrainSessionData extends AbstractWebSocketSessionData {
    private ModelCode clientCode;
    private boolean isTrainCompleted;

    public WebSocketTrainSessionData(long startTime, ContainerRunner runner) {
        super(startTime, runner);
    }
}
