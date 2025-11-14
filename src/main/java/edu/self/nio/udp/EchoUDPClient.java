package edu.self.nio.udp;

public class EchoUDPClient {
    public static void main(String[] args) {
        System.out.println("Echo UDP Client Starting...");
        try(var channel = java.nio.channels.DatagramChannel.open()) {
            var remoteAddress = new java.net.InetSocketAddress("localhost", 9050);
            channel.connect(remoteAddress);
            while (!channel.isConnected()) {
                java.util.concurrent.locks.LockSupport.parkNanos(100_000);
            }

            var buffer = java.nio.ByteBuffer.allocateDirect(65507);
            String message = "Hello from EchoUDPClient";
            buffer.put(message.getBytes());
            buffer.flip();

            channel.send(buffer, remoteAddress);
            System.out.println("Sent: [" + message + "]");

            buffer.clear();
            channel.receive(buffer);
            buffer.flip();

            StringBuilder receivedMessage = new StringBuilder();
            while (buffer.hasRemaining()) {
                receivedMessage.append((char) buffer.get());
            }
            System.out.println("Received from server: [" + receivedMessage + "]");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
