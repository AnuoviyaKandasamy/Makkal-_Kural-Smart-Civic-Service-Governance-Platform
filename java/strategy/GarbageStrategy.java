package strategy;

public class GarbageStrategy implements DepartmentStrategy {
    @Override
    public int assignDepartment(String complaintType) {
        return 1;
    }
}
