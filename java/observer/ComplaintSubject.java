package observer;

import java.util.ArrayList;
import java.util.List;

public class ComplaintSubject {

    // =========================
    // SINGLETON INSTANCE
    // =========================

    private static volatile ComplaintSubject instance;

    // =========================
    // OBSERVERS LIST
    // =========================

    private List<ComplaintObserver> observers =
            new ArrayList<>();

    // =========================
    // PRIVATE CONSTRUCTOR
    // =========================

    private ComplaintSubject() {}

    // =========================
    // THREAD SAFE SINGLETON
    // =========================

    public static ComplaintSubject getInstance() {

        if (instance == null) {

            synchronized (ComplaintSubject.class) {

                if (instance == null) {

                    instance = new ComplaintSubject();
                }
            }
        }

        return instance;
    }

    // =========================
    // ADD OBSERVER (FIXED)
    // =========================

    public void addObserver(ComplaintObserver observer) {

        observers.add(observer);
    }

    // =========================
    // REMOVE OBSERVER
    // =========================

    public void removeObserver(ComplaintObserver observer) {

        observers.remove(observer);
    }

    // =========================
    // NOTIFY ALL OBSERVERS
    // =========================

    public void notifyObservers(String message) {

        for (ComplaintObserver observer : observers) {

            observer.update(message);
        }
    }

    // =========================
    // CLEAR ALL OBSERVERS
    // =========================

    public void removeAllObservers() {

        observers.clear();
    }
}