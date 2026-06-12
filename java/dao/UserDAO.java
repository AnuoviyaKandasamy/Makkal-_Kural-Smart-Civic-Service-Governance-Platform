package dao;

import model.User;
import java.util.List;

public interface UserDAO {
    boolean registerUser(User user);
    User loginUser(String email);
    boolean isEmailExists(String email);
    User getAvailableStaff(String wardNumber, String department);
    User getAvailableStaffForDepartment(String department);
    boolean updateStaffAvailability(int staffId, boolean available);
    List<User> getUsersByRole(String role);
    boolean deleteUser(int id);
    boolean updateUserStatus(int id, boolean active);
    User getUserById(int id);
    boolean updateUser(User user);
    boolean updatePassword(String email, String hashedPassword);
}