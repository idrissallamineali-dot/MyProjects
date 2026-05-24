package dao;

import model.Parent;
import java.util.List;

public interface IParentDao {
    void save(Parent parent);
    Parent findById(int id);
    Parent findByEmail(String email);
    List<Parent> findAll();
    void update(Parent parent);
    void delete(int id);
}
