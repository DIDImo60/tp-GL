package repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:uni_accounts.db";
    private static Connection connection;

    private DatabaseManager() {}

    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL);
            initTables(connection);
        }
        return connection;
    }

    private static void initTables(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            // تفعيل قيود المفاتيح الأجنبية في SQLite
            stmt.execute("PRAGMA foreign_keys = ON;");

            // 1. جدول الطلبة الأساسي
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS students (
                    id TEXT PRIMARY KEY,
                    full_name TEXT NOT NULL,
                    email TEXT NOT NULL,
                    level TEXT,
                    major TEXT,
                    phone TEXT,
                    status TEXT NOT NULL DEFAULT 'PENDING'
                );
            """);

            // 2. جدول الخدمات الإضافية (Decorator Pattern)
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS student_services (
                    service_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    student_id TEXT NOT NULL,
                    service_name TEXT NOT NULL,
                    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
                );
            """);

            // 3. جدول المواد الدراسية للطالب
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS student_courses (
                    course_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    student_id TEXT NOT NULL,
                    course_name TEXT NOT NULL,
                    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
                );
            """);
        }
    }
}