package observer;

public class StaffObserver
        implements NotificationObserver {

    private final String staffName;

    public StaffObserver(
            String staffName
    ) {

        this.staffName =
                staffName;
    }

    @Override
    public void update(
            String message
    ) {

        System.out.println(

                "Staff Notification to "
                        + staffName
                        + " : "
                        + message
        );
    }
}