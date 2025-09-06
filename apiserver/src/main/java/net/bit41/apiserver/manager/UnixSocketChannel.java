package net.bit41.apiserver.manager;

import java.net.UnixDomainSocketAddress;
import java.nio.channels.ServerSocketChannel;

public record UnixSocketChannel(
        UnixDomainSocketAddress addr,
        ServerSocketChannel serverChannel
) {
}
