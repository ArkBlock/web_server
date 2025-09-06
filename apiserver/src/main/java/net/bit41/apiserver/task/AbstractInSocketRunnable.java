package net.bit41.apiserver.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.manager.UnixSocketManager;

import java.io.IOException;
import java.nio.channels.SocketChannel;
import java.util.UUID;

@RequiredArgsConstructor
@Slf4j
public abstract class AbstractInSocketRunnable implements Runnable {

    protected final UnixSocketManager unixSocketManager;
    protected final ObjectMapper mapper;

    protected final UUID runId;

    @Override
    public void run() {
        try (SocketChannel sock = unixSocketManager.accept(runId)) {
            while (isExternalSocketOpen()) {
                var rawPacket = unixSocketManager.readInternalSocketPacket(sock);
                if (rawPacket == null)
                    break;

                if (!handleRawPacket(rawPacket)) {
                    // Close the socket.
                    break;
                }
            }
        } catch (Exception ex) {
            log.error("The error is occurred in the internal socket!", ex);
        } finally {
            unixSocketManager.close(runId);
        }
    }

    protected abstract boolean handleRawPacket(String rawPacket) throws IOException;

    public abstract boolean isExternalSocketOpen();
}
