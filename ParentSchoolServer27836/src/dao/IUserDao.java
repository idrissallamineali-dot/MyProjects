package dao;

import model.User;
import java.util.List;

public interface IUserDao {
    void save(User user);
    User findById(int id);
    User findByEmail(String email);
    User findByPhone(String phoneNumber);
    List<User> findAll();
    void update(User user);
    void delete(int id);
}
