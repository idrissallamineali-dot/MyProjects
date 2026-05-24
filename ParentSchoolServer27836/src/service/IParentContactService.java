package service;

import model.ParentContact;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IParentContactService extends Remote {
    boolean addParentContact(ParentContact contact) throws RemoteException;
    ParentContact findById(int id) throws RemoteException;
    ParentContact findByStudentId(int studentId) throws RemoteException;
    List<ParentContact> findAll() throws RemoteException;
    boolean updateParentContact(ParentContact contact) throws RemoteException;
    boolean deleteParentContact(int id) throws RemoteException;
}
