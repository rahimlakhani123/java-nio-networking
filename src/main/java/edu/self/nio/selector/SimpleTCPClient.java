package edu.self.nio.selector;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.util.concurrent.locks.LockSupport;

public class SimpleTCPClient {

    public static void main(String[] args) throws IOException {
        System.out.println("Simple TCP Client started...");
        var socketChannel = java.nio.channels.SocketChannel.open();
        socketChannel.connect(new java.net.InetSocketAddress("localhost", 9000));
        java.nio.ByteBuffer byteBuffer = java.nio.ByteBuffer.allocate(1024);
        while (true) {
            byteBuffer.clear();
            go(byteBuffer, socketChannel);
            LockSupport.parkNanos(30_000_000_000L);
        }
    }

    private static void go(ByteBuffer byteBuffer, SocketChannel socketChannel) throws IOException {
        String message = "Hello from SimpleTCPClient at " + System.currentTimeMillis();
        byteBuffer.put(message.getBytes());
        byteBuffer.flip();
        while (byteBuffer.hasRemaining()) {
            socketChannel.write(byteBuffer);
        }
        byteBuffer.clear();
        socketChannel.read(byteBuffer);
        byteBuffer.flip();
        byte[] bytes = new byte[byteBuffer.remaining()];
        byteBuffer.get(bytes);
        String receivedMessage = new String(bytes);
        System.out.println("Received from server: " + receivedMessage);
    }
}
