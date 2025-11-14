package edu.self.nio.selector;

import java.util.concurrent.locks.LockSupport;

public class SimpleUDPTimeClient {
    public static void main(String[] args) {
        System.out.println("Simple UDP Time Client started...");
        try(var channel = java.nio.channels.DatagramChannel.open()) {
            var remoteAddress = new java.net.InetSocketAddress("localhost", 9999);

            var buffer = java.nio.ByteBuffer.allocateDirect(65507);
            String message = "Hello from EchoUDPClient";
            buffer.put(message.getBytes());
            buffer.flip();

            channel.send(buffer, remoteAddress);
            System.out.println("Sent: [" + message + "]");
            while(true) {
                buffer.clear();
                channel.receive(buffer);
                buffer.flip();
                StringBuilder receivedMessage = new StringBuilder();
                while (buffer.hasRemaining()) {
                    receivedMessage.append((char) buffer.get());
                }
                System.out.println("Received from server: [" + receivedMessage + "]");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
