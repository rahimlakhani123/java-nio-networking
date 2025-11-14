package edu.self.nio.udp;

import java.net.DatagramPacket;
import java.net.DatagramSocket;

public class SimpleUDPServer {
    public static void main(String[] args) {
        System.out.println("UDP Server Starting...");

        try(DatagramSocket socket = new DatagramSocket(9000)) {
            System.out.println("UDP Server is running on port 9000");
            // Server logic would go here
            while(true){
                DatagramPacket packet =
                        new DatagramPacket(new byte[64], 64);
                socket.receive(packet);
                var message  = new String(packet.getData());
                System.out.println(message);
                socket.send(new DatagramPacket(message.getBytes(),
                        message.length(), packet.getAddress(), packet.getPort()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
