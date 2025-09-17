package net.bit41.apiserver.manager;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
@RequiredArgsConstructor
public class UnixSocketManager {
    private final FileManager fileManager;

    private final Map<UUID, UnixSocketChannel> sockets = new ConcurrentHashMap<>();

    public ServerSocketChannel init(UUID runId) throws IOException {
        var addr = UnixDomainSocketAddress.of(fileManager.getTmpCodeSockPath(runId));

        try {
            var serverChannel = ServerSocketChannel.open(StandardProtocolFamily.UNIX);
            serverChannel.bind(addr);
            serverChannel.configureBlocking(true);

            sockets.put(runId, new UnixSocketChannel(addr, serverChannel));

            return serverChannel;
        } catch (IOException ex) {
            throw new IOException("The internal UNIX socket for code running is broken. " + ex.getMessage(), ex);
        }
    }

    public void close(UUID runId) {
        var socket = sockets.get(runId);
        try {
            socket.serverChannel().close();
        } catch (IOException ignored) {
            // no-op
        }

        // UNIX Socket file must be removed manually.
        socket.addr().getPath().toFile().delete();

        sockets.remove(runId);
    }

    public SocketChannel accept(UUID runId) throws IOException {
        return sockets.get(runId).serverChannel().accept();
    }

    public String readInternalSocketPacket(SocketChannel sock) throws IOException {
        var bufSize = ByteBuffer.allocate(4);
        if (sock.read(bufSize) < 0)
            return null;
        bufSize.position(0);
        var packetSize = bufSize.getInt();

        ByteBuffer buf = ByteBuffer.allocate(packetSize);
        while (buf.hasRemaining()) {
            int r = sock.read(buf);
            if (r < 0)
                throw new IOException("The internal socket EOF is found, but not expected.");
        }
        buf.flip();

        return StandardCharsets.UTF_8.decode(buf).toString();
    }
}
