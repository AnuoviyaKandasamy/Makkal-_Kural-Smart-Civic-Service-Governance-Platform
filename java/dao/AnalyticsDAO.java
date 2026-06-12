package dao;

import model.DashboardStats;
import java.util.Map;
import java.util.List;
import model.Complaint;

public interface AnalyticsDAO {

    DashboardStats getDashboardStats();

    Map<String, Integer> getStatusAnalytics();

    Map<String, Integer> getPriorityAnalytics();

    Map<Integer, Integer> getDepartmentAnalytics();
    
    // Feature 2: Get coordinates for Heatmap
    List<Complaint> getGeoAnalytics();
}