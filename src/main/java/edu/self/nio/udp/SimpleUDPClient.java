package edu.self.nio.udp;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;
import java.util.concurrent.locks.LockSupport;

public class SimpleUDPClient {
    public static void main(String[] args) throws IOException {
        System.out.println("UDP Client Starting...");
        DatagramSocket socket = new DatagramSocket();
        InetSocketAddress serverAddress = new InetSocketAddress("localhost", 9000);
        socket.connect(serverAddress);
        while (!socket.isConnected()) {
            LockSupport.parkNanos(100_000);
        }

        String message = "Hello from SimpleUDPClient";
        byte[] messageBytes = message.getBytes();
        DatagramPacket sendPacket = new DatagramPacket(
                messageBytes, messageBytes.length,
                serverAddress.getAddress(), serverAddress.getPort());
        DatagramPacket packet = new DatagramPacket(messageBytes, messageBytes.length);
        socket.send(sendPacket);
        socket.receive(packet);
        String receivedMessage = new String(packet.getData(), 0, packet.getLength());
        System.out.println("Received from server: " + receivedMessage);
        socket.close();
    }
}
