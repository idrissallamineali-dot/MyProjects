package Util;

import model.*;
import org.hibernate.Session;
import org.hibernate.Transaction;


public class DataSeeder {

    public static void main(String[] args) {
        System.out.println("=== Aspiration Academy Data Seeder ===");
        try {
            seedTeachers();
            seedParents();
            seedCourses();
            seedStudents();
            assignTeachersToCourses();
            assignStudentsToCourses();
            System.out.println("\n=== Done! Log in with any account using password: School@2024 ===");
        } catch (Exception e) {
            System.err.println("Seeder failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            HibernateUtil.getSessionFactory().close();
        }
    }

    

    @SuppressWarnings("unchecked")
    private static User findUser(Session s, String email) {
        return (User) s.createQuery("from User where email = :e")
                       .setParameter("e", email).uniqueResult();
    }

    @SuppressWarnings("unchecked")
    private static Parent findParent(Session s, String email) {
        return (Parent) s.createQuery("from Parent where email = :e")
                         .setParameter("e", email).uniqueResult();
    }

    @SuppressWarnings("unchecked")
    private static Course findCourse(Session s, String code) {
        return (Course) s.createQuery("from Course where courseCode = :c")
                         .setParameter("c", code).uniqueResult();
    }

    @SuppressWarnings("unchecked")
    private static Student findStudent(Session s, String email) {
        return (Student) s.createQuery("from Student where email = :e")
                          .setParameter("e", email).uniqueResult();
    }

    
    
    
    private static void seedTeachers() {
        Object[][] teachers = {
            {"Dr. James Okafor",  "j.okafor@aspiration.edu",  "0701110001"},
            {"Mrs. Amina Diallo", "a.diallo@aspiration.edu",  "0701110002"},
            {"Mr. Samuel Mensah", "s.mensah@aspiration.edu",  "0701110003"},
            {"Ms. Fatima Traore", "f.traore@aspiration.edu",  "0701110004"},
            {"Mr. Kwame Asante",  "k.asante@aspiration.edu",  "0701110005"},
        };
        Session s = HibernateUtil.getSessionFactory().openSession();
        try {
            for (Object[] t : teachers) {
                String email = (String) t[1];
                if (findUser(s, email) != null) {
                    System.out.println("[SKIP] Teacher exists: " + email); continue;
                }
                Transaction tx = s.beginTransaction();
                s.save(new User((String)t[0], email, (String)t[2],
                                PasswordUtil.hashPassword("School@2024"), "Teacher"));
                tx.commit();
                System.out.println("[OK] Teacher: " + t[0]);
            }
        } finally { s.close(); }
    }

    
    
    
    private static void seedParents() {
        Object[][] parents = {
            {"Robert",  "Nkrumah",   "r.nkrumah@gmail.com",   "0711110001"},
            {"Grace",   "Osei",      "g.osei@gmail.com",      "0711110002"},
            {"Ibrahim", "Coulibaly", "i.coulibaly@gmail.com", "0711110003"},
            {"Marie",   "Toure",     "m.toure@gmail.com",     "0711110004"},
            {"Charles", "Boateng",   "c.boateng@gmail.com",   "0711110005"},
        };
        Session s = HibernateUtil.getSessionFactory().openSession();
        try {
            for (Object[] p : parents) {
                String email = (String) p[2];
                
                if (findParent(s, email) == null) {
                    Transaction tx = s.beginTransaction();
                    s.save(new Parent((String)p[0], (String)p[1], email, (String)p[3]));
                    tx.commit();
                    System.out.println("[OK] Parent entity: " + p[0] + " " + p[1]);
                } else {
                    System.out.println("[SKIP] Parent entity exists: " + email);
                }
                
                if (findUser(s, email) == null) {
                    Transaction tx = s.beginTransaction();
                    s.save(new User(p[0] + " " + p[1], email, (String)p[3],
                                   PasswordUtil.hashPassword("School@2024"), "Parent"));
                    tx.commit();
                    System.out.println("[OK] Parent user: " + email);
                } else {
                    System.out.println("[SKIP] Parent user exists: " + email);
                }
            }
        } finally { s.close(); }
    }

    
    
    
    private static void seedCourses() {
        String[][] courses = {
            {"MATH101", "Mathematics - Fundamentals"},
            {"ENG102",  "English Language and Composition"},
            {"SCI103",  "General Science"},
            {"HIS104",  "World History"},
            {"ICT105",  "Introduction to Computing"},
            {"BIO106",  "Biology"},
            {"PHY107",  "Physics"},
            {"FRE108",  "French Language"},
        };
        Session s = HibernateUtil.getSessionFactory().openSession();
        try {
            for (String[] c : courses) {
                if (findCourse(s, c[0]) != null) {
                    System.out.println("[SKIP] Course exists: " + c[0]); continue;
                }
                Transaction tx = s.beginTransaction();
                s.save(new Course(c[0], c[1]));
                tx.commit();
                System.out.println("[OK] Course: " + c[0] + " - " + c[1]);
            }
        } finally { s.close(); }
    }

    
    
    
    private static void seedStudents() {
        
        Object[][] students = {
            {"Emmanuel", "Nkrumah",   "e.nkrumah@students.edu",   "0721110001", "r.nkrumah@gmail.com"},
            {"Abena",    "Nkrumah",   "ab.nkrumah@students.edu",  "0721110002", "r.nkrumah@gmail.com"},
            {"Kofi",     "Osei",      "k.osei@students.edu",      "0721110003", "g.osei@gmail.com"},
            {"Ama",      "Coulibaly", "a.coulibaly@students.edu", "0721110004", "i.coulibaly@gmail.com"},
            {"Moussa",   "Coulibaly", "m.coulibaly@students.edu", "0721110005", "i.coulibaly@gmail.com"},
            {"Mariama",  "Toure",     "mari.toure@students.edu",  "0721110006", "m.toure@gmail.com"},
            {"Daniel",   "Boateng",   "d.boateng@students.edu",   "0721110007", "c.boateng@gmail.com"},
            {"Adjoa",    "Osei",      "adj.osei@students.edu",    "0721110008", "g.osei@gmail.com"},
        };
        Session s = HibernateUtil.getSessionFactory().openSession();
        try {
            for (Object[] st : students) {
                String email = (String) st[2];
                if (findStudent(s, email) != null) {
                    System.out.println("[SKIP] Student exists: " + email); continue;
                }
                Parent parent = findParent(s, (String) st[4]);
                Transaction tx = s.beginTransaction();
                Student student = new Student((String)st[0], (String)st[1], email, (String)st[3]);
                if (parent != null) student.setParent(parent);
                s.save(student);
                tx.commit();
                System.out.println("[OK] Student: " + st[0] + " " + st[1]);
            }
        } finally { s.close(); }
    }

    
    
    
    private static void assignTeachersToCourses() {
        String[][] assignments = {
            {"MATH101", "j.okafor@aspiration.edu"},
            {"ENG102",  "a.diallo@aspiration.edu"},
            {"SCI103",  "s.mensah@aspiration.edu"},
            {"HIS104",  "f.traore@aspiration.edu"},
            {"ICT105",  "k.asante@aspiration.edu"},
            {"BIO106",  "s.mensah@aspiration.edu"},
            {"PHY107",  "j.okafor@aspiration.edu"},
            {"FRE108",  "a.diallo@aspiration.edu"},
        };
        Session s = HibernateUtil.getSessionFactory().openSession();
        try {
            for (String[] a : assignments) {
                Course course  = findCourse(s, a[0]);
                User   teacher = findUser(s, a[1]);
                if (course == null || teacher == null) continue;
                boolean alreadyAssigned = false;
                for (User t : course.getTeachers()) {
                    if (t.getEmail().equals(a[1])) { alreadyAssigned = true; break; }
                }
                if (alreadyAssigned) {
                    System.out.println("[SKIP] Already assigned: " + a[1] + " -> " + a[0]); continue;
                }
                Transaction tx = s.beginTransaction();
                course.getTeachers().add(teacher);
                s.update(course);
                tx.commit();
                System.out.println("[OK] Assigned " + teacher.getName() + " -> " + a[0]);
            }
        } finally { s.close(); }
    }

    
    
    
    private static void assignStudentsToCourses() {
        Object[][] enrolments = {
            {"e.nkrumah@students.edu",   new String[]{"MATH101","ENG102","SCI103","ICT105"}},
            {"ab.nkrumah@students.edu",  new String[]{"MATH101","ENG102","HIS104","FRE108"}},
            {"k.osei@students.edu",      new String[]{"SCI103","BIO106","PHY107","MATH101"}},
            {"a.coulibaly@students.edu", new String[]{"ENG102","HIS104","FRE108","ICT105"}},
            {"m.coulibaly@students.edu", new String[]{"MATH101","PHY107","SCI103","BIO106"}},
            {"mari.toure@students.edu",  new String[]{"ENG102","FRE108","HIS104","ICT105"}},
            {"d.boateng@students.edu",   new String[]{"MATH101","ICT105","PHY107","SCI103"}},
            {"adj.osei@students.edu",    new String[]{"BIO106","ENG102","FRE108","HIS104"}},
        };
        Session s = HibernateUtil.getSessionFactory().openSession();
        try {
            for (Object[] e : enrolments) {
                String studentEmail = (String) e[0];
                String[] codes = (String[]) e[1];
                Student student = findStudent(s, studentEmail);
                if (student == null) continue;
                for (String code : codes) {
                    Course course = findCourse(s, code);
                    if (course == null) continue;
                    boolean enrolled = false;
                    for (Course c : student.getCourses()) {
                        if (c.getCourseCode().equals(code)) { enrolled = true; break; }
                    }
                    if (enrolled) {
                        System.out.println("[SKIP] Already enrolled: " + studentEmail + " in " + code); continue;
                    }
                    Transaction tx = s.beginTransaction();
                    student.getCourses().add(course);
                    s.update(student);
                    tx.commit();
                    System.out.println("[OK] Enrolled " + studentEmail + " in " + code);
                }
            }
        } finally { s.close(); }
    }
}
