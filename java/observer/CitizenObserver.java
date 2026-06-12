package observer;

import websocket.NotificationSocket;

public class CitizenObserver implements ComplaintObserver {

    private final String citizenName;

    public CitizenObserver(String citizenName) {
        this.citizenName = citizenName;
    }

    @Override
    public void update(String message) {
        System.out.println("Citizen Notification to " + citizenName + " : " + message);
        // Broadcast via WebSocket to update UI in real-time
        NotificationSocket.broadcast(message);
    }
}