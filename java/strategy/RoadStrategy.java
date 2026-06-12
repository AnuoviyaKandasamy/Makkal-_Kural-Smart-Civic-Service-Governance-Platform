package strategy;

public class RoadStrategy implements DepartmentStrategy {
    @Override
    public int assignDepartment(String complaintType) {
        return 3;
    }
}
