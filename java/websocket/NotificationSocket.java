package websocket;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnOpen;
import jakarta.websocket.OnMessage;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

@ServerEndpoint("/ws/notifications")
public class NotificationSocket {

    private static final Set<Session> sessions =
            new CopyOnWriteArraySet<>();

    /* =========================
       CONNECT
    ========================= */

    @OnOpen
    public void onOpen(Session session) {

        sessions.add(session);

        System.out.println(
                "Client connected: "
                        + session.getId()
        );
    }

    /* =========================
       RECEIVE
    ========================= */

    @OnMessage
    public void onMessage(
            String message,
            Session session
    ) {

        System.out.println(
                "Received: "
                        + message
        );
    }

    /* =========================
       DISCONNECT
    ========================= */

    @OnClose
    public void onClose(Session session) {

        sessions.remove(session);

        System.out.println(
                "Client disconnected: "
                        + session.getId()
        );
    }

    /* =========================
       SEND TO ALL
    ========================= */

    public static void broadcast(
            String message
    ) {

        for (Session session : sessions) {

            try {

                if (
                        session.isOpen()
                ) {

                    session
                            .getBasicRemote()
                            .sendText(message);
                }

            } catch (Exception e) {

                e.printStackTrace();
            }
        }
    }
}