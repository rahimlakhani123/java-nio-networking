package edu.self.nio.tcp;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Set;
import java.util.concurrent.*;

import static edu.self.nio.tcp.Constant.PORT;

public class TcpTimeServer {
    // to track all connected clients
    static Set<SocketChannel> socketChannels = ConcurrentHashMap.newKeySet();
    static ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    public static void main(String[] args) {
        System.out.println("Time server started...");
        // periodically push time update to all connected clients
        executor.scheduleAtFixedRate(() -> {
            try {
                pushUpdateToConnectedClient();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }, 10, 10, java.util.concurrent.TimeUnit.SECONDS);


        try (ServerSocketChannel serverSocketChannel =
                     ServerSocketChannel.open()) {
            serverSocketChannel.bind(new java.net.InetSocketAddress(PORT));
            while (true) {
                // blocking call, wait for new client connection
                var socketChannel = serverSocketChannel.accept();
                socketChannels.add(socketChannel);
                System.out.println("Accepted connection from " + socketChannel.getRemoteAddress());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void pushUpdateToConnectedClient() throws IOException {
        ByteBuffer byteBuffer = ByteBuffer.allocate(64);
        System.out.println(" Pushed update to connected clients " + socketChannels.size());
        String currentTime = java.time.LocalDateTime.now().toString();
        System.out.println(" Observed Time " + currentTime);
        for (SocketChannel socketChannel : socketChannels) {
            byteBuffer.put(currentTime.getBytes());
            // flip so that it can be read from the beginning
            byteBuffer.flip();
            try {
                // if client is dead , IOException will be thrown
                socketChannel.write(byteBuffer);
            } catch (IOException e) {
                // if IO exception , remove the dead client
                socketChannels.remove(socketChannel);
            } finally {
                byteBuffer.clear();
            }
        }
    }
}
