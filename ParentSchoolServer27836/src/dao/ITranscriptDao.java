package dao;

import model.Transcript;
import java.util.List;

public interface ITranscriptDao {
    void save(Transcript transcript);
    List<Transcript> findByStudentId(int studentId);
    List<Transcript> findByStudentName(String name);
    List<Transcript> findAll();
    void update(Transcript transcript);
    void delete(int id);
}
