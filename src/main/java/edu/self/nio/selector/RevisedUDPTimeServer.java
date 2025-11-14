package edu.self.nio.selector;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.channels.DatagramChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

public class RevisedUDPTimeServer {
    private static final int PORT = 9999;
    private static final int UPDATE_INTERVAL_SECONDS = 30;

    private static final Set<InetSocketAddress> clients = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        // Implementation goes here
        try (var datagramChannel = DatagramChannel.open();
             var selector = Selector.open()) {

            datagramChannel.socket().bind(new InetSocketAddress(PORT));
            // Further implementation would go here
            datagramChannel.configureBlocking(false);
            datagramChannel.register(selector, SelectionKey.OP_READ);

            System.out.println("Revised UDP Time Server started on port 9999");
            startPublicationThread(datagramChannel);
            // The rest of the server logic would be implemented here
            while (true) {
                if (selector.select() == 0) {
                    continue;
                }
                for (SelectionKey key : selector.selectedKeys()) {
                    if (key.isReadable()) {
                        var channel = (DatagramChannel) key.channel();
                        var buffer = java.nio.ByteBuffer.allocate(64);
                        InetSocketAddress clientAddress = (InetSocketAddress) channel.receive(buffer);
                        System.out.println("Registered client: " + clientAddress);
                        if (clientAddress != null) {
                            clients.add(clientAddress);
                            System.out.println("Client subscribed: " + clientAddress + ". Total subscribers: " + clients.size());
                        }
                    }
                }
                selector.selectedKeys().clear();
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void startPublicationThread(DatagramChannel datagramChannel) {
        ScheduledExecutorService scheduler =
                Executors.newSingleThreadScheduledExecutor(
                        Thread.ofVirtual().factory()
                );

        scheduler.scheduleAtFixedRate(() -> broadcastTime(datagramChannel), 0, UPDATE_INTERVAL_SECONDS, java.util.concurrent.TimeUnit.SECONDS);
    }

    private static void broadcastTime(DatagramChannel datagramChannel) {
        String message = "Date: " + new java.util.Date(System.currentTimeMillis());
        var buffer = java.nio.ByteBuffer.allocate(64);
        buffer.put(message.getBytes());
        buffer.flip();
        synchronized (clients) {
            for (SocketAddress client : clients) {
                try {
                    buffer.rewind();
                    datagramChannel.send(buffer, client);
                    System.out.println("Sent: " + message + " to: " + client);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}

