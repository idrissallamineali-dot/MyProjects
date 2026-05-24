package service;

import model.Transcript;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ITranscriptService extends Remote {
    boolean saveTranscript(Transcript transcript) throws RemoteException;
    List<Transcript> getTranscriptsByStudentId(int studentId) throws RemoteException;
    List<Transcript> getTranscriptsByStudentName(String studentName) throws RemoteException;
    List<Transcript> getAllTranscripts() throws RemoteException;
    boolean updateTranscript(Transcript transcript) throws RemoteException;
    boolean deleteTranscript(int id) throws RemoteException;
}