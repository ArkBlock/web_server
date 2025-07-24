package net.bit41.apiserver.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.dto.internal.optimize.InOptimizeEndPacket;
import net.bit41.apiserver.dto.internal.optimize.InOptimizeInitPacket;
import net.bit41.apiserver.dto.internal.optimize.InOptimizePacket;
import net.bit41.apiserver.dto.sse.optimize.OptimizeEndAckPacket;
import net.bit41.apiserver.dto.sse.optimize.OptimizeInitAckPacket;
import net.bit41.apiserver.dto.sse.optimize.OptimizePacket;
import net.bit41.apiserver.manager.UnixSocketManager;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.UUID;

@Slf4j
public class InOptimizeSocketRunnable extends AbstractInSocketRunnable {

    private final SseEmitter emitter;

    private boolean isEmitterOpen = true;

    public InOptimizeSocketRunnable(UnixSocketManager unixSocketManager, ObjectMapper mapper, UUID runId, SseEmitter emitter) {
        super(unixSocketManager, mapper, runId);

        this.emitter = emitter;

        emitter.onCompletion(() -> isEmitterOpen = false);
    }

    @Override
    protected boolean handleRawPacket(String rawPacket) throws IOException {
        var inPacket = mapper.readValue(rawPacket, InOptimizePacket.class);
        log.debug("The internal optimize packet is received: {}", inPacket);

        switch (inPacket.getId()) {
            case Init -> handleInInitPacket((InOptimizeInitPacket) inPacket);
            case End -> {
                handleInEndPacket((InOptimizeEndPacket) inPacket);
                // Close the socket.
                return false;
            }
        }

        return true;
    }

    private void handleInInitPacket(InOptimizeInitPacket packet) throws IOException {
        var ssePacket = OptimizeInitAckPacket.builder().build();

        sendEmitterPacket(ssePacket);
    }

    private void handleInEndPacket(InOptimizeEndPacket packet) throws IOException {
        // FIXME: 임시 변환 코드
        for (var layer : packet.getProject().layers) {
            for (var opt : layer.options.entrySet()) {
                if (opt.getValue() instanceof Integer) {
                    opt.setValue(java.util.concurrent.ThreadLocalRandom.current().nextInt(1_000));
                }
            }
        }

        var ssePacket = OptimizeEndAckPacket.builder()
                .project(packet.getProject())
                .build();

        sendEmitterPacket(ssePacket);
    }

    private void sendEmitterPacket(OptimizePacket packet) throws IOException {
        if (!isExternalSocketOpen())
            return;

        emitter.send(SseEmitter.event()
                .data(mapper.writeValueAsString(packet), MediaType.APPLICATION_JSON));
    }

    @Override
    public boolean isExternalSocketOpen() {
        return isEmitterOpen;
    }
}
