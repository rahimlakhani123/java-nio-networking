package edu.self.nio.udp;

import java.nio.channels.DatagramChannel;

public class EchoUDPServer {
    public static void main(String[] args) {
        System.out.println("Echo UDP Server Starting...");
        try(var channel = DatagramChannel.open();
            var socket = channel.socket()) {
            socket.bind(new java.net.InetSocketAddress(9050));
            var buffer = java.nio.ByteBuffer.allocateDirect(65507);
            while (true) {
                var clientAddress = channel.receive(buffer);
                buffer.flip();

                // Mark and then reset so that it will send properly
                buffer.mark();
                System.out.print("Received: [");
                StringBuilder message = new StringBuilder();
                while (buffer.hasRemaining()) {
                    message.append((char) buffer.get());
                }
                System.out.println(message + "]");
                buffer.reset();

                channel.send(buffer, clientAddress);
                System.out.println("Sent: [" + message + "]");
                buffer.clear();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
