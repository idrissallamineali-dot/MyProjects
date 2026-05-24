 package implementation;

import dao.IUserDao;
import dao.UserDaoImpl;
import model.User;
import service.IUserService;
import Util.ActiveMQManager;
import Util.PasswordUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import Util.HibernateUtil;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public class UserServiceImpl extends UnicastRemoteObject implements IUserService {

    private IUserDao userDao;
    
    
    private Map<String, String[]> otpStore = new ConcurrentHashMap<>();

    public UserServiceImpl() throws RemoteException {
        super();
        this.userDao = new UserDaoImpl();
    }

    @Override
    public User loginUser(String email, String password) throws RemoteException {
        try {
            User user = userDao.findByEmail(email);
            if (user != null) {
                
                if (PasswordUtil.verifyPassword(password, user.getPassword())) {
                    return user;
                }
                
                if (password.equals(user.getPassword())) {
                    return user;
                }
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean addUser(User user) throws RemoteException {
        try {
            
            if (user.getPhoneNumber() != null && !user.getPhoneNumber().trim().isEmpty()) {
                User existingByPhone = userDao.findByPhone(user.getPhoneNumber().trim());
                if (existingByPhone != null) {
                    throw new RemoteException("DUPLICATE_PHONE: Phone number '" + user.getPhoneNumber() + "' is already registered to another user.");
                }
            }
            String plainPassword = user.getPassword();
            user.setPassword(PasswordUtil.hashPassword(plainPassword));
            userDao.save(user);

            
            if ("Parent".equalsIgnoreCase(user.getRole())) {
                try {
                    dao.IParentDao parentDao = new dao.ParentDaoImpl();
                    model.Parent existingParent = parentDao.findByEmail(user.getEmail());
                    if (existingParent == null) {
                        model.Parent p = new model.Parent();
                        String name = user.getName();
                        String firstName = name;
                        String lastName = "";
                        int spaceIdx = name.indexOf(" ");
                        if (spaceIdx > 0) {
                            firstName = name.substring(0, spaceIdx);
                            lastName = name.substring(spaceIdx + 1);
                        }
                        p.setFirstName(firstName);
                        p.setLastName(lastName);
                        p.setEmail(user.getEmail());
                        p.setPhoneNumber(user.getPhoneNumber() != null ? user.getPhoneNumber() : "");
                        parentDao.save(p);
                    }
                } catch (Exception ex) {
                    System.out.println("Warning: Could not sync parent to parents table - " + ex.getMessage());
                }
            }

            
            try {
                ActiveMQManager.sendMessage("WELCOME|" + user.getEmail() + "|" + user.getName() + "|" + plainPassword);
            } catch (Exception ex) {
                System.out.println("Warning: Could not send welcome email - " + ex.getMessage());
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    @Override
    public boolean saveUser(User user) throws RemoteException {
        return addUser(user);
    }

    @Override
    public boolean updateUser(User user) throws RemoteException {
        try {
            User existing = userDao.findById(user.getId());
            String oldEmail = null;
            String oldRole  = null;
            if (existing != null) {
                oldEmail = existing.getEmail();
                oldRole  = existing.getRole();
                String newPass = user.getPassword();
                if (newPass != null && !newPass.equals(existing.getPassword()) && !newPass.contains(":")) {
                    user.setPassword(PasswordUtil.hashPassword(newPass));
                }
            } else {
                String pass = user.getPassword();
                if (pass != null && !pass.contains(":")) {
                    user.setPassword(PasswordUtil.hashPassword(pass));
                }
            }

            
            if (user.getPhoneNumber() != null && !user.getPhoneNumber().trim().isEmpty()) {
                User existingByPhone = userDao.findByPhone(user.getPhoneNumber().trim());
                if (existingByPhone != null && existingByPhone.getId() != user.getId()) {
                    throw new RemoteException("DUPLICATE_PHONE: Phone number '" + user.getPhoneNumber() + "' is already registered to another user.");
                }
            }

            
            dao.IParentDao parentDao = new dao.ParentDaoImpl();
            if ("Parent".equalsIgnoreCase(user.getRole())) {
                model.Parent p = null;
                if (oldEmail != null) {
                    p = parentDao.findByEmail(oldEmail);
                }
                if (p == null) {
                    p = parentDao.findByEmail(user.getEmail());
                }
                boolean isNew = false;
                if (p == null) {
                    p = new model.Parent();
                    isNew = true;
                }
                String name = user.getName();
                String firstName = name;
                String lastName = "";
                int spaceIdx = name.indexOf(" ");
                if (spaceIdx > 0) {
                    firstName = name.substring(0, spaceIdx);
                    lastName = name.substring(spaceIdx + 1);
                }
                p.setFirstName(firstName);
                p.setLastName(lastName);
                p.setEmail(user.getEmail());
                p.setPhoneNumber(user.getPhoneNumber() != null ? user.getPhoneNumber() : "");
                if (isNew) {
                    parentDao.save(p);
                } else {
                    parentDao.update(p);
                }
            } else {
                
                if (oldRole != null && "Parent".equalsIgnoreCase(oldRole)) {
                    model.Parent p = parentDao.findByEmail(oldEmail != null ? oldEmail : user.getEmail());
                    if (p != null) {
                        disassociateParentFromStudents(p.getId());
                        parentDao.delete(p.getId());
                    }
                }
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteUser(int id) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            User existing = (User) session.get(User.class, id);
            if (existing != null) {
                if ("Parent".equalsIgnoreCase(existing.getRole())) {
                    model.Parent p = (model.Parent) session.createQuery("FROM Parent WHERE email = :email")
                        .setParameter("email", existing.getEmail())
                        .uniqueResult();
                    if (p != null) {
                        session.createQuery("UPDATE Student s SET s.parent = null WHERE s.parent.id = :pid")
                            .setParameter("pid", p.getId())
                            .executeUpdate();
                        session.delete(p);
                    }
                }
                
                if ("Teacher".equalsIgnoreCase(existing.getRole())) {
                    
                    session.createSQLQuery("DELETE FROM course_teachers WHERE user_id = :uid")
                        .setParameter("uid", id)
                        .executeUpdate();
                }
                
                session.delete(existing);
            }
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        } finally {
            session.close();
        }
    }

    @Override
    public User findUserById(int id) throws RemoteException {
        try {
            return userDao.findById(id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public User findUserByEmail(String email) throws RemoteException {
        try {
            return userDao.findByEmail(email);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public User findUserByPhone(String phoneNumber) throws RemoteException {
        try {
            return userDao.findByPhone(phoneNumber);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<User> findAllUsers() throws RemoteException {
        try {
            return userDao.findAll();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public String generateOtp(String email) throws RemoteException {
        try {
            String otp = String.format("%06d", new Random().nextInt(999999));
            String timestamp = String.valueOf(System.currentTimeMillis());
            otpStore.put(email, new String[]{otp, timestamp});
            
            try {
                ActiveMQManager.sendMessage("OTP|" + email + "|" + otp);
            } catch (Exception mqEx) {
                System.out.println("ActiveMQ not available - OTP not emailed (check console instead)");
            }
            
            System.out.println("========== OTP for " + email + ": " + otp + " ==========");
            return otp;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean verifyOtp(String email, String otp) throws RemoteException {
        try {
            String[] stored = otpStore.get(email);
            if (stored == null) return false;

            String storedOtp = stored[0];
            long storedTime = Long.parseLong(stored[1]);
            long now = System.currentTimeMillis();

            
            if (now - storedTime > 300000) {
                otpStore.remove(email);
                return false;
            }

            if (storedOtp.equals(otp)) {
                otpStore.remove(email); 
                return true;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void disassociateParentFromStudents(int parentId) {
        try {
            dao.IStudentDao studentDao = new dao.StudentDaoImpl();
            List<model.Student> students = studentDao.findAll();
            if (students != null) {
                for (model.Student s : students) {
                    if (s.getParent() != null && s.getParent().getId() == parentId) {
                        s.setParent(null);
                        studentDao.update(s);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error disassociating parent " + parentId + " from students: " + e.getMessage());
            e.printStackTrace();
        }
    }
}