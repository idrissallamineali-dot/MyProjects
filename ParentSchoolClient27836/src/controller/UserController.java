package controller;

import model.User;
import service.IUserService;
import java.util.List;

public class UserController {
    private IUserService userService;

    public UserController() {
        this.userService = RMIConnection.getService("user-service", IUserService.class);
    }

    public User login(String email, String password) {
        try { return userService.loginUser(email, password); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }

    
    public boolean addUser(User user) throws Exception {
        return userService.addUser(user);
    }

    
    public boolean updateUser(User user) throws Exception {
        return userService.updateUser(user);
    }

    public boolean deleteUser(int id) {
        try { return userService.deleteUser(id); }
        catch (Exception e) { e.printStackTrace(); return false; }
    }

    public List<User> findAllUsers() {
        try { return userService.findAllUsers(); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }

    public User findUserById(int id) {
        try { return userService.findUserById(id); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }

    public User findUserByEmail(String email) {
        try { return userService.findUserByEmail(email); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }

    public User findUserByPhone(String phone) {
        try { return userService.findUserByPhone(phone); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }

    public String generateOtp(String email) {
        try { return userService.generateOtp(email); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }

    public boolean verifyOtp(String email, String otp) {
        try { return userService.verifyOtp(email, otp); }
        catch (Exception e) { e.printStackTrace(); return false; }
    }
}
