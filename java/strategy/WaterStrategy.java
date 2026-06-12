package strategy;

public class WaterStrategy implements DepartmentStrategy {
    @Override
    public int assignDepartment(String complaintType) {
        return 2;
    }
}
