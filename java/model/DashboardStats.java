package model;

public class DashboardStats {

    private int totalComplaints;
    private int openComplaints;
    private int resolvedComplaints;
    private int escalatedComplaints;
    
    // New metrics for Admin Dashboard
    private int totalCitizens;
    private int totalStaff;

    public int getTotalComplaints() {
        return totalComplaints;
    }

    public void setTotalComplaints(int totalComplaints) {
        this.totalComplaints = totalComplaints;
    }

    public int getOpenComplaints() {
        return openComplaints;
    }

    public void setOpenComplaints(int openComplaints) {
        this.openComplaints = openComplaints;
    }

    public int getResolvedComplaints() {
        return resolvedComplaints;
    }

    public void setResolvedComplaints(int resolvedComplaints) {
        this.resolvedComplaints = resolvedComplaints;
    }

    public int getEscalatedComplaints() {
        return escalatedComplaints;
    }

    public void setEscalatedComplaints(int escalatedComplaints) {
        this.escalatedComplaints = escalatedComplaints;
    }

    public int getTotalCitizens() {
        return totalCitizens;
    }

    public void setTotalCitizens(int totalCitizens) {
        this.totalCitizens = totalCitizens;
    }

    public int getTotalStaff() {
        return totalStaff;
    }

    public void setTotalStaff(int totalStaff) {
        this.totalStaff = totalStaff;
    }
}
