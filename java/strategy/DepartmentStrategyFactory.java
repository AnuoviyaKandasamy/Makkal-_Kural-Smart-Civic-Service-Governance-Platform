package strategy;

public class DepartmentStrategyFactory {

    public static DepartmentStrategy getStrategy(String type) {

        if(type.equalsIgnoreCase("garbage")) {

            return new GarbageStrategy();

        }
        else if(type.equalsIgnoreCase("water")) {

            return new WaterStrategy();

        }
        else if(type.equalsIgnoreCase("road")) {

            return new RoadStrategy();
        }

        return null;
    }
}