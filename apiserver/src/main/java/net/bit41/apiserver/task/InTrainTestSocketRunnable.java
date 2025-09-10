package net.bit41.apiserver.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.controller.websocket.data.WebSocketTrainSessionData;
import net.bit41.apiserver.dto.internal.train.InTrainPacket;
import net.bit41.apiserver.dto.internal.train.InTrainTestEndPacket;
import net.bit41.apiserver.dto.internal.train.InTrainTestInitPacket;
import net.bit41.apiserver.dto.internal.train.InTrainTestProgressPacket;
import net.bit41.apiserver.dto.websocket.train.TrainPacket;
import net.bit41.apiserver.dto.websocket.train.TrainTestEndAckPacket;
import net.bit41.apiserver.dto.websocket.train.TrainTestInitAckPacket;
import net.bit41.apiserver.dto.websocket.train.TrainTestProgressAckPacket;
import net.bit41.apiserver.manager.UnixSocketManager;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.UUID;

@Slf4j
public class InTrainTestSocketRunnable extends AbstractInSocketRunnable {

    private final WebSocketSession session;
    private final WebSocketTrainSessionData sessionData;

    public InTrainTestSocketRunnable(UnixSocketManager unixSocketManager, ObjectMapper mapper, UUID runId, WebSocketSession session, WebSocketTrainSessionData sessionData) {
        super(unixSocketManager, mapper, runId);

        this.session = session;
        this.sessionData = sessionData;
    }

    @Override
    protected boolean handleRawPacket(String rawPacket) throws IOException {
        var inPacket = mapper.readValue(rawPacket, InTrainPacket.class);
        log.debug("The internal optimize packet is received: {}", inPacket);

        switch (inPacket.getId()) {
            case TestInit -> handleInTestInitPacket((InTrainTestInitPacket) inPacket);
            case TestProgress -> handleInTestProgressPacket((InTrainTestProgressPacket) inPacket);
            case End -> {
                handleInTestEndPacket((InTrainTestEndPacket) inPacket);
                // Close the socket.
                return false;
            }
        }

        return true;
    }

    private void handleInTestInitPacket(InTrainTestInitPacket packet) throws IOException {
        var wsPacket = TrainTestInitAckPacket.builder().build();

        sendWebSocketPacket(wsPacket);
    }

    private void handleInTestProgressPacket(InTrainTestProgressPacket packet) throws IOException {
        var wsPacket = TrainTestProgressAckPacket.builder()
                .images(packet.getImages())

                .build();

        sendWebSocketPacket(wsPacket);
    }

    private void handleInTestEndPacket(InTrainTestEndPacket packet) throws IOException {
        var wsPacket = TrainTestEndAckPacket.builder()
                .duration(System.currentTimeMillis() - sessionData.getStartTime())

                .result(packet.getResult())

                .build();

        sendWebSocketPacket(wsPacket);
    }

    private void sendWebSocketPacket(TrainPacket packet) throws IOException {
        if (!isExternalSocketOpen())
            return;

        session.sendMessage(new TextMessage(mapper.writeValueAsString(packet)));
    }

    @Override
    public boolean isExternalSocketOpen() {
        return session.isOpen();
    }
}
