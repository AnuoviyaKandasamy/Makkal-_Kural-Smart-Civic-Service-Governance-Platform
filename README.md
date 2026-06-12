Makkal Kural – Smart Civic Service Governance Platform
Overview

Makkal Kural is a Full-Stack Civic Service Governance Platform designed to bridge the communication gap between citizens and government authorities. The platform enables citizens to register grievances, track complaint status in real-time, and receive updates regarding issue resolution. It provides dedicated dashboards for Citizens, Government Officers, and Administrators to ensure efficient complaint management and transparent governance.

Features
Citizen Module
User Registration and Login
Secure JWT Authentication
Raise New Complaints
View Complaint History
Track Complaint Status
Receive Resolution Updates
Officer Module
View Assigned Complaints
Update Complaint Status
Add Resolution Notes
Manage Department-Specific Requests
Admin Module
Manage Users
Manage Departments
Assign Complaints to Officers
Monitor Complaint Resolution Progress
Generate System Reports
Technology Stack
Backend
Java Servlets
JDBC
JWT Authentication
RESTful Architecture Principles
Frontend
HTML5
CSS3
JavaScript (ES6)
Database
MySQL
Architecture
Layered Architecture
MVC Design Pattern
System Architecture
Presentation Layer
        │
        ▼
Controller Layer (Servlets)
        │
        ▼
Service Layer
        │
        ▼
DAO Layer
        │
        ▼
MySQL Database

The application follows Layered Architecture to ensure:

Separation of Concerns
Better Maintainability
Scalability
Easy Testing
Clean Code Practices
Authentication & Security
JWT-Based Authentication
Role-Based Access Control (RBAC)
Secure Password Handling
Protected Routes
Authorization Based on User Roles

Roles:

Citizen
Officer
Admin
Database Design

Main Entities:

Users
Departments
Complaints
Complaint Status
Officers
Notifications

Relationships:

User
 │
 ├── Complaints
 │
 └── Notifications

Department
 │
 └── Officers

Officer
 │
 └── Assigned Complaints
Project Objectives
Digitize grievance management processes.
Improve transparency between citizens and government departments.
Enable real-time complaint tracking.
Reduce manual paperwork and processing delays.
Provide centralized complaint management.
Key Learnings

Through this project I gained practical experience in:

Full-Stack Java Development
Java Servlets
JWT Authentication
JDBC Connectivity
MySQL Database Design
MVC Architecture
Layered Architecture
Role-Based Access Control
Software Design Principles
Clean Code Practices
Future Enhancements
Email Notifications
SMS Alerts
Complaint Priority Management
File Attachment Support
Dashboard Analytics
Mobile Application Integration
Geo-Location Based Complaint Tracking
Screenshots

Add project screenshots here:

/screenshots
    ├── Login Page
    ├── Citizen Dashboard
    ├── Officer Dashboard
    ├── Admin Dashboard
    └── Complaint Tracking Page
Author

Anuoviya K
Full-Stack Java Developer

📧 anuoviya181@gmail.com
🔗 GitHub: https://github.com/AnuoviyaKandasamy

Project Status

✅ Completed
🚀 Ready for Feature Enhancements and Production Improvements.
