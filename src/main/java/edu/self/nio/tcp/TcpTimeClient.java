package edu.self.nio.tcp;

import java.io.IOException;
import java.nio.channels.SocketChannel;

public class TcpTimeClient {

    public static void main(String[] args) throws IOException {
        System.out.println("Time client started...");
        var socketChannel = SocketChannel.open();
        socketChannel.connect(new java.net.InetSocketAddress("localhost", Constant.PORT));
        java.nio.ByteBuffer byteBuffer = java.nio.ByteBuffer.allocate(1024);
        while (true) {
            socketChannel.read(byteBuffer);
            byteBuffer.flip();
            byte[] bytes = new byte[byteBuffer.remaining()];
            byteBuffer.get(bytes);
            String currentTime = new String(bytes);
            System.out.println("Current time from server: " + currentTime);
            byteBuffer.clear();
        }
    }
}
