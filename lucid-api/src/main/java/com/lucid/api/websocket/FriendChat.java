package com.lucid.api.websocket;

import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

// ws://localhost:8080/websocket/chat/vicky123?token=...

@Component
@ServerEndpoint("/websocket/chat/{friend-name}")
public class FriendChat {

    private static final Logger logger = LoggerFactory.getLogger(FriendChat.class);

    private static final Map<String, Session> sessions = new HashMap<>();

    @OnOpen
    public void onOpen(Session session, EndpointConfig config, @PathParam("friend-name") String friendName) throws IOException {
        logger.info("Opening websocket connection for friend: {}, Session ID: {}", friendName, session.getId());
        sessions.put(session.getId(), session);
    }

    @OnMessage
    public void onMessage(Session session, String message) {
        try {
            logger.info("Received message from client {}: {}", session.getId(), message);
            for (Session s : sessions.values()) {
                if (!s.getId().equals(session.getId())) {  // don't send the message back to the sender
                    s.getBasicRemote().sendText(session.getId() + ": " + message);
                }
            }
        } catch (Exception e) {
            logger.error("Error sending message from Session ID: {}", session.getId(), e);
        }
    }

    @OnClose
    public void onClose(Session session) {
        logger.info("Closing websocket connection for Session ID: {}", session.getId());
        sessions.remove(session.getId());
    }

    @OnError
    public void error(Session session, Throwable t) {
        logger.error("Connection problems, runtime errors from message handlers, or conversion errors when decoding messages for Session ID: {}", session.getId(), t);
    }
}
