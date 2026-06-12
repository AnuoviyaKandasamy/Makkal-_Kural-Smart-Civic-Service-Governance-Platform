package model;

import java.util.Date;

public class User {

    private int id;
    private String name;
    private String email;
    private String password;
    private String role; // CITIZEN, STAFF, ADMIN
    private String phone;
    private String address;
    private String governmentId;
    
    // Links to new schema tables
    private Integer departmentId;
    private Integer zoneId;
    private Integer wardId;
    
    // Compatibility fields
    private String department;
    private String wardNumber;
    private String zoneName;

    // For convenience in UI (to show names instead of IDs)
    private String departmentName;

    private boolean isAvailable;
    private Date createdAt;
    private Date updatedAt;

    // Security Questions
    private String securityQ1;
    private String securityA1;
    private String securityQ2;
    private String securityA2;
    private String securityQ3;
    private String securityA3;

    public User() {}

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getGovernmentId() { return governmentId; }
    public void setGovernmentId(String governmentId) { this.governmentId = governmentId; }

    public Integer getDepartmentId() { return departmentId; }
    public void setDepartmentId(Integer departmentId) { this.departmentId = departmentId; }

    public Integer getZoneId() { return zoneId; }
    public void setZoneId(Integer zoneId) { this.zoneId = zoneId; }

    public Integer getWardId() { return wardId; }
    public void setWardId(Integer wardId) { this.wardId = wardId; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getWardNumber() { return wardNumber; }
    public void setWardNumber(String wardNumber) { this.wardNumber = wardNumber; }

    public String getZoneName() { return zoneName; }
    public void setZoneName(String zoneName) { this.zoneName = zoneName; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    public String getSecurityQ1() { return securityQ1; }
    public void setSecurityQ1(String securityQ1) { this.securityQ1 = securityQ1; }

    public String getSecurityA1() { return securityA1; }
    public void setSecurityA1(String securityA1) { this.securityA1 = securityA1; }

    public String getSecurityQ2() { return securityQ2; }
    public void setSecurityQ2(String securityQ2) { this.securityQ2 = securityQ2; }

    public String getSecurityA2() { return securityA2; }
    public void setSecurityA2(String securityA2) { this.securityA2 = securityA2; }

    public String getSecurityQ3() { return securityQ3; }
    public void setSecurityQ3(String securityQ3) { this.securityQ3 = securityQ3; }

    public String getSecurityA3() { return securityA3; }
    public void setSecurityA3(String securityA3) { this.securityA3 = securityA3; }
}