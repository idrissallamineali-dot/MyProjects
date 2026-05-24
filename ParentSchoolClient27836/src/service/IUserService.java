package service;

import model.User;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IUserService extends Remote {
    User loginUser(String email, String password) throws RemoteException;
    boolean addUser(User user) throws RemoteException;
    boolean saveUser(User user) throws RemoteException;
    boolean updateUser(User user) throws RemoteException;
    boolean deleteUser(int id) throws RemoteException;
    User findUserById(int id) throws RemoteException;
    User findUserByEmail(String email) throws RemoteException;
    User findUserByPhone(String phoneNumber) throws RemoteException;
    List<User> findAllUsers() throws RemoteException;
    String generateOtp(String email) throws RemoteException;
    boolean verifyOtp(String email, String otp) throws RemoteException;
}