package repository;

import models.*;
import observer.AccountEventManager;
import state.*;

import java.sql.*;
import java.util.*;

public class StudentRepository {
    private static StudentRepository instance;
    private final Map<String, StudentAccount> accounts = new HashMap<>();

    private StudentRepository() {
        loadFromDatabase(); // تحميل البيانات المحفوظة فور تشغيل النظام
    }

    public static synchronized StudentRepository getInstance() {
        if (instance == null) {
            instance = new StudentRepository();
        }
        return instance;
    }

    // 1. إضافة طالب جديد إلى القاعدة والذاكرة
    public boolean addAccount(StudentAccount account) {
    if (account == null || accounts.containsKey(account.getid())) {
        return false;
    }

    String sqlStudent = "INSERT INTO students (id, full_name, email, level, major, phone, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
    String sqlCourse  = "INSERT INTO student_courses (student_id, course_name) VALUES (?, ?)";

    try (Connection conn = DatabaseManager.getConnection()) {
        // 1. حفظ البيانات الأساسية للطالب
        try (PreparedStatement pstmt = conn.prepareStatement(sqlStudent)) {
            pstmt.setString(1, account.getid());
            pstmt.setString(2, account.getfullName());
            pstmt.setString(3, account.getemail());
            pstmt.setString(4, account.getlevel());
            pstmt.setString(5, account.getmajor());
            pstmt.setString(6, account.getphone());
            pstmt.setString(7, account.getStatu());
            pstmt.executeUpdate();
        }

        // 2. حفظ قائمة المواد الدراسية إن وُجدت
        List<String> courses = account.getcourses();
        if (courses != null && !courses.isEmpty()) {
            try (PreparedStatement courseStmt = conn.prepareStatement(sqlCourse)) {
                for (String courseName : courses) {
                    courseStmt.setString(1, account.getid());
                    courseStmt.setString(2, courseName);
                    courseStmt.addBatch();
                }
                courseStmt.executeBatch();
            }
        }

        accounts.put(account.getid(), account);
        AccountEventManager.getInstance().notifyObservers("CREATED", account);
        return true;

    } catch (SQLException e) {
        System.err.println("SQL Insert Error: " + e.getMessage());
        return false;
    }
}


    public boolean updateAccount(String id, String newName, String newEmail, String newLevel,
                                 String newMajor, String newPhone, List<String> newCourses) {
        StudentAccount acc = accounts.get(id);
        if (acc == null) return false;

        String sqlUpdateStudent = "UPDATE students SET full_name = ?, email = ?, level = ?, major = ?, phone = ? WHERE id = ?";
        String sqlDeleteCourses = "DELETE FROM student_courses WHERE student_id = ?";
        String sqlInsertCourse  = "INSERT INTO student_courses (student_id, course_name) VALUES (?, ?)";

        try (Connection conn = DatabaseManager.getConnection()) {
            // 1. تحديث البيانات الأساسية
            try (PreparedStatement pstmt = conn.prepareStatement(sqlUpdateStudent)) {
                pstmt.setString(1, newName);
                pstmt.setString(2, newEmail);
                pstmt.setString(3, newLevel);
                pstmt.setString(4, newMajor);
                pstmt.setString(5, newPhone);
                pstmt.setString(6, id);
                pstmt.executeUpdate();
            }

            // 2. تحديث قائمة المواد في SQLite (حذف القديمة وإدراج القائمة المحدثة)
            try (PreparedStatement delStmt = conn.prepareStatement(sqlDeleteCourses)) {
                delStmt.setString(1, id);
                delStmt.executeUpdate();
            }
            try (PreparedStatement insStmt = conn.prepareStatement(sqlInsertCourse)) {
                for (String course : newCourses) {
                    insStmt.setString(1, id);
                    insStmt.setString(2, course);
                    insStmt.addBatch();
                }
                insStmt.executeBatch();
            }

            // 3. تحديث الكائن في الذاكرة وإشعار المراقبين
            acc.setfullName(newName);
            acc.setemail(newEmail);
            acc.setlevel(newLevel);
            acc.setmajor(newMajor);
            acc.setphone(newPhone);
            acc.setcourses(newCourses);

            AccountEventManager.getInstance().notifyObservers("UPDATED", acc);
            return true;

        } catch (SQLException e) {
            System.err.println("SQL Update Error: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteAccount(String id) {
        StudentAccount acc = accounts.get(id);
        if (acc == null) return false;
    
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, id);
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                accounts.remove(id);
                AccountEventManager.getInstance().notifyObservers("DELETED", acc);
                return true;
            }
            return false;
        
        } catch (SQLException e) {
            System.err.println("SQL Delete Error: " + e.getMessage());
            return false;
        }
    }

    // 2. تحديث حالة الطالب في القاعدة عند تغير State
    public void updateAccountStatus(String id, String newStatus) {
        String sql = "UPDATE students SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newStatus);
            pstmt.setString(2, id);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 3. حفظ خدمة Decorator جديدة للطالب في القاعدة
    public void saveStudentService(String studentId, String serviceName) {
        String sql = "INSERT INTO student_services (student_id, service_name) VALUES (?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, studentId);
            pstmt.setString(2, serviceName);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 4. استرجاع الطلبة وحالاتهم وخدماتهم عند بدء البرنامج
    private void loadFromDatabase() {
    String sqlStudents = "SELECT * FROM students";
    String sqlServices = "SELECT service_name FROM student_services WHERE student_id = ?";
    String sqlCourses  = "SELECT course_name FROM student_courses WHERE student_id = ?";

    try (Connection conn = DatabaseManager.getConnection();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(sqlStudents)) {

        while (rs.next()) {
            String id = rs.getString("id");

            StudentAccount acc = new StudentAccountBuilder(
                    id,
                    rs.getString("full_name"),
                    rs.getString("email")
            )
            .level(rs.getString("level"))
            .major(rs.getString("major"))
            .phone(rs.getString("phone"))
            .build();

            // 2. استرجاع الحالة (State Pattern)
            String status = rs.getString("status");
            switch (status) {
                case "ACTIVE"    -> acc.setState(new ActiveState());
                case "SUSPENDED" -> acc.setState(new SuspendedState());
                case "CLOSED"    -> acc.setState(new ClosedState());
                default          -> acc.setState(new PendingState());
            }

            // 3. استرجاع الخدمات المضافة (Decorator Pattern)
            try (PreparedStatement srvStmt = conn.prepareStatement(sqlServices)) {
                srvStmt.setString(1, id);
                try (ResultSet srvRs = srvStmt.executeQuery()) {
                    while (srvRs.next()) {
                        acc.addService(srvRs.getString("service_name"));
                    }
                }
            }

            // 4. استرجاع المواد الدراسية المسجلة
            List<String> loadedCourses = new ArrayList<>();
            try (PreparedStatement crsStmt = conn.prepareStatement(sqlCourses)) {
                crsStmt.setString(1, id);
                try (ResultSet crsRs = crsStmt.executeQuery()) {
                    while (crsRs.next()) {
                        loadedCourses.add(crsRs.getString("course_name"));
                    }
                }
            }
            acc.setcourses(loadedCourses);

            accounts.put(id, acc);
        }
    } catch (SQLException e) {
        System.err.println("SQL Load Error: " + e.getMessage());
    }
}

    public StudentAccount findById(String id) {
        return accounts.get(id);
    }

    public List<StudentAccount> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }
}