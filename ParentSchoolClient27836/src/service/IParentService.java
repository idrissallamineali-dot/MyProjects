package service;

import model.Parent;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IParentService extends Remote {
    boolean addParent(Parent parent) throws RemoteException;
    Parent findParentById(int id) throws RemoteException;
    Parent findParentByEmail(String email) throws RemoteException;
    List<Parent> findAllParents() throws RemoteException;
    boolean updateParent(Parent parent) throws RemoteException;
    boolean deleteParent(int id) throws RemoteException;
}
