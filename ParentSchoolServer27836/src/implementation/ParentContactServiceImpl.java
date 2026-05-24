package implementation;

import dao.IParentContactDao;
import dao.ParentContactDaoImpl;
import model.ParentContact;
import service.IParentContactService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class ParentContactServiceImpl extends UnicastRemoteObject implements IParentContactService {

    private IParentContactDao contactDao;

    public ParentContactServiceImpl() throws RemoteException {
        super();
        this.contactDao = new ParentContactDaoImpl();
    }

    @Override
    public boolean addParentContact(ParentContact contact) throws RemoteException {
        try {
            contactDao.save(contact);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public ParentContact findById(int id) throws RemoteException {
        try {
            return contactDao.findById(id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public ParentContact findByStudentId(int studentId) throws RemoteException {
        try {
            return contactDao.findByStudentId(studentId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<ParentContact> findAll() throws RemoteException {
        try {
            return contactDao.findAll();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean updateParentContact(ParentContact contact) throws RemoteException {
        try {
            contactDao.update(contact);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteParentContact(int id) throws RemoteException {
        try {
            contactDao.delete(id);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
