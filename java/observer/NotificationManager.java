package observer;

import java.util.ArrayList;
import java.util.List;

public class NotificationManager {

    private final List<
            NotificationObserver
            > observers =
            new ArrayList<>();

    /* =========================
       ADD OBSERVER
    ========================== */

    public void addObserver(
            NotificationObserver observer
    ) {

        observers.add(observer);
    }

    /* =========================
       REMOVE OBSERVER
    ========================== */

    public void removeObserver(
            NotificationObserver observer
    ) {

        observers.remove(observer);
    }

    /* =========================
       NOTIFY ALL
    ========================== */

    public void notifyObservers(
            String message
    ) {

        for (
                NotificationObserver observer
                : observers
        ) {

            observer.update(
                    message
            );
        }
    }
}