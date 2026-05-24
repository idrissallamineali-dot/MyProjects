package dao;

import model.ParentContact;
import java.util.List;

public interface IParentContactDao {
    void save(ParentContact contact);
    ParentContact findById(int id);
    ParentContact findByStudentId(int studentId);
    List<ParentContact> findAll();
    void update(ParentContact contact);
    void delete(int id);
}
