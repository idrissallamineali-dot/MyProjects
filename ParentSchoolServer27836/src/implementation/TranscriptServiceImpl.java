package implementation;

import dao.ITranscriptDao;
import dao.TranscriptDaoImpl;
import model.Transcript;
import service.ITranscriptService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class TranscriptServiceImpl extends UnicastRemoteObject implements ITranscriptService {

    private ITranscriptDao transcriptDao;

    public TranscriptServiceImpl() throws RemoteException {
        super();
        this.transcriptDao = new TranscriptDaoImpl();
    }

    @Override
    public boolean saveTranscript(Transcript transcript) throws RemoteException {
        try {
            transcriptDao.save(transcript);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Transcript> getTranscriptsByStudentId(int studentId) throws RemoteException {
        try {
            return Util.HibernateDetacher.detachTranscriptList(transcriptDao.findByStudentId(studentId));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Transcript> getTranscriptsByStudentName(String studentName) throws RemoteException {
        try {
            return Util.HibernateDetacher.detachTranscriptList(transcriptDao.findByStudentName(studentName));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Transcript> getAllTranscripts() throws RemoteException {
        try {
            return Util.HibernateDetacher.detachTranscriptList(transcriptDao.findAll());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean updateTranscript(Transcript transcript) throws RemoteException {
        try {
            transcriptDao.update(transcript);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteTranscript(int id) throws RemoteException {
        try {
            transcriptDao.delete(id);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}