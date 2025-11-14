package edu.self.nio.selector;

import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;

public class RevisedEchoTCPServer {

    public static void main(String[] args) {
        // Implementation goes here
        try(ServerSocketChannel serverSocketChannel = ServerSocketChannel.open();
            var serverSocket = serverSocketChannel.socket();
            var selector = Selector.open()) {
            serverSocket.bind(new InetSocketAddress(9000));
            System.out.println("Revised Echo TCP Server started on port 9000");
            // Further implementation would go here
            serverSocketChannel.configureBlocking(false);
            serverSocketChannel.register(selector, java.nio.channels.SelectionKey.OP_ACCEPT);
            // The rest of the server logic would be implemented here
            var buffer = ByteBuffer.allocate(1024);
            while(true){
                if(selector.select() == 0){
                    continue;
                }
                for(SelectionKey key : selector.selectedKeys()){
                    if(key.isAcceptable()){
                        var serverChannel = (ServerSocketChannel) key.channel();
                        var clientChannel = serverChannel.accept();
                        clientChannel.configureBlocking(false);
                        clientChannel.register(selector, java.nio.channels.SelectionKey.OP_READ);
                        System.out.println("Accepted connection from " + clientChannel.getRemoteAddress());
                    }
                    if(key.isReadable()){
                        var clientChannel = (java.nio.channels.SocketChannel) key.channel();
                        buffer.clear();
                        int bytesRead = clientChannel.read(buffer);
                        if(bytesRead == -1){
                            clientChannel.close();
                            System.out.println("Connection closed by client");
                        } else {
                            buffer.flip();
                            clientChannel.write(buffer);
                            System.out.println("Echoed " + bytesRead + " bytes to " + clientChannel.getRemoteAddress());
                        }
                    }
                }
                selector.selectedKeys().clear();
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
