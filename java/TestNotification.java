import service.ComplaintService;

public class TestNotification {

    public static void main(
            String[] args
    ) {

        ComplaintService service =
                new ComplaintService();

        service.updateStatus(
                101,
                "RESOLVED",
                1,
                "Nilla"
        );
    }
}