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

    private final Map<UUID, UnixSocket> sockets = new ConcurrentHashMap<>();

    public ServerSocketChannel init(UUID runId) throws IOException {
        var addr = UnixDomainSocketAddress.of(fileManager.getTmpCodeSockPath(runId));

        try {
            var serverChannel = ServerSocketChannel.open(StandardProtocolFamily.UNIX);
            serverChannel.bind(addr);
            serverChannel.configureBlocking(true);

            sockets.put(runId, new UnixSocket(addr, serverChannel));

            return serverChannel;
        } catch (IOException ex) {
            throw new IOException("The internal UNIX socket for code running is broken. " + ex.getMessage(), ex);
        }
    }

    public void close(UUID runId) {
        var socket = sockets.get(runId);
        try {
            socket.serverChannel().close();
        } catch (IOException ignored) {}

        // UNIX Socket file must be removed manually.
        socket.addr().getPath().toFile().delete();

        sockets.remove(runId);
    }

    public SocketChannel accept(UUID runId) throws IOException {
        return sockets.get(runId).serverChannel().accept();
    }

    public String readInternalRunPacket(SocketChannel sock) throws IOException {
        var bufSize = ByteBuffer.allocate(4);
        if (sock.read(bufSize) < 0)
            return null;
        bufSize.position(0);
        var packetSize = bufSize.getInt();

        var buf = ByteBuffer.allocate(packetSize);
        if (sock.read(buf) < 0)
            throw new IOException("The internal socket EOF is found, but not expected.");
        buf.position(0);

        return StandardCharsets.UTF_8.decode(buf).toString();
    }
}

record UnixSocket(
        UnixDomainSocketAddress addr,
        ServerSocketChannel serverChannel
) {}
