package implementation;

import dao.IParentDao;
import dao.ParentDaoImpl;
import model.Parent;
import service.IParentService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class ParentServiceImpl extends UnicastRemoteObject implements IParentService {

    private IParentDao parentDao;

    public ParentServiceImpl() throws RemoteException {
        super();
        this.parentDao = new ParentDaoImpl();
    }

    @Override
    public boolean addParent(Parent parent) throws RemoteException {
        try {
            parentDao.save(parent);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Parent findParentById(int id) throws RemoteException {
        try {
            return Util.HibernateDetacher.detachParent(parentDao.findById(id));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Parent findParentByEmail(String email) throws RemoteException {
        try {
            return Util.HibernateDetacher.detachParent(parentDao.findByEmail(email));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Parent> findAllParents() throws RemoteException {
        try {
            return Util.HibernateDetacher.detachParentList(parentDao.findAll());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean updateParent(Parent parent) throws RemoteException {
        try {
            parentDao.update(parent);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteParent(int id) throws RemoteException {
        try {
            parentDao.delete(id);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
