package observer;

public class AdminObserver
        implements NotificationObserver {

    private final String adminName;

    public AdminObserver(
            String adminName
    ) {

        this.adminName =
                adminName;
    }

    @Override
    public void update(
            String message
    ) {

        System.out.println(

                "Admin Notification to "
                        + adminName
                        + " : "
                        + message
        );
    }
}