package com.chatapp.server;

import org.glassfish.tyrus.server.Server;

public class ChatServer {
    public static void main(String[] args) {
        Server server = new Server("localhost", 8080, "/", null, ChatServerEndpoint.class);
        try {
            server.start();
            System.out.println("Server started at ws://localhost:8080/chat");
            Thread.currentThread().join(); // Keep server running
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            server.stop();
        }
    }
}
