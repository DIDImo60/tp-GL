package facade;

import adapter.Target;
import adapter.Adapter;
import composite.AcademicUnit;
import decorator.BasicStudentService;
import decorator.DynamicServiceDecorator;
import decorator.StudentService;
import models.StudentAccount;
import models.StudentAccountBuilder;
import observer.AccountEventManager;
import observer.AdminDashboard;
import observer.AuditObserver;
import observer.EmailNotifier;
import repository.StudentRepository;
import export.ExportService;
import export.StudentExporter;
import legacy.*;

import java.io.File;
import java.util.Collection;
import java.util.List;

// Pattern: Facade - Role: Unified Subsystem Interface
public class UniAccountsFacade {

    private final StudentRepository repository;
    private final AccountEventManager eventManager;

    public UniAccountsFacade() {
        // ربط المستودع ومدير الأحداث (Singleton)
        this.repository = StudentRepository.getInstance();
        this.eventManager = AccountEventManager.getInstance();

        // تسجيل المراقبين الثلاثة تلقائياً عند تشغيل النظام (Observer)
        this.eventManager.addObserver(new AuditObserver());
        this.eventManager.addObserver(new EmailNotifier());
        this.eventManager.addObserver(new AdminDashboard());
    }

    // 1. إنشاء طالب جديد وحفظه (Builder + Singleton + Observer)
// داخل UniAccountsFacade.java
public boolean createStudent(String id, String fullName, String email, String level, String major, String phone, List<String> courses) {
    StudentAccount account = new StudentAccountBuilder(id, fullName, email)
            .level(level)
            .major(major)
            .phone(phone)
            .courses(courses)
            .build();
    return repository.addAccount(account);
}


public boolean deleteStudent(String id) {
    return repository.deleteAccount(id);
}

// 2. دالة تعديل معلومات طالب موجود
public boolean updateStudent(String id, String newName, String newEmail, String newLevel,
                             String newMajor, String newPhone, List<String> newCourses) {
    return repository.updateAccount(id, newName, newEmail, newLevel, newMajor, newPhone, newCourses);
}

    // 2. استنساخ طالب من قالب جاهز (Prototype + Singleton + Observer)
    public boolean cloneStudent(StudentAccount template, String newId, String newName, String newEmail) {
        if (template == null) return false;
        StudentAccount cloned = template.clone();
        cloned.setid(newId);
        cloned.setfullName(newName);
        cloned.setemail(newEmail);
        return repository.addAccount(cloned);
    }

    // 3. إدارة حالات الحساب (State + Observer)
    public boolean activateStudent(String id) {
        StudentAccount acc = repository.findById(id);
        if (acc == null) return false;
        acc.activate();
        return true;
    }

    public boolean suspendStudent(String id) {
        StudentAccount acc = repository.findById(id);
        if (acc == null) return false;
        acc.suspend();
        return true;
    }

    public boolean closeStudent(String id) {
        StudentAccount acc = repository.findById(id);
        if (acc == null) return false;
        acc.close();
        return true;
    }

    // 4. إضافة خدمات ديناميكية لطالب (Decorator)
    public String addServicesToStudent(String id, String serviceNames) {
        StudentAccount acc = repository.findById(id);
        if (acc == null) return "الطالب غير موجود.";

        if (serviceNames != null && !serviceNames.trim().isEmpty()) {
            acc.addService(serviceNames.trim());
            repository.saveStudentService(id, serviceNames);
        }
        return acc.getServicesDescription();
    }

    // 5. استيراد الطلبة من النظام القديم (Adapter + Singleton + Observer)
    public int importLegacyStudents() {
        Adapter importer = new Adapter(new LegacyStudentSystem());
        List<StudentAccount> importedList = importer.getStudents();

        int addedCount = 0;
        for (StudentAccount acc : importedList) {
            if (repository.addAccount(acc)) {
                eventManager.notifyObservers("IMPORTED", acc);
                addedCount++;
            }
        }
        return addedCount;
    }

    // 6. تصدير الحسابات بالصيغة التي يختارها المستخدم (Strategy)
    public void exportAccounts(StudentExporter strategy, File file) {
        try {
           ExportService export = new ExportService(strategy);;
            
            export.executeExport(repository.getAllAccounts(), file);
            
        } catch (Exception e) {
            System.err.println( e.getMessage());
        }
    }

    public void assignStudentToUnit(AcademicUnit unit, String StudentId){
        StudentAccount acc = repository.findById(StudentId);
        if(unit != null && acc != null){
            unit.Add(acc);
        }
    }

    // 7. حساب إجمالي الطلبة في وحدة إدارية (Composite)
    public int getTotalStudentsInUnit(AcademicUnit unit) {
        return (unit != null) ? unit.getAccountCount() : 0;
    }

    // 8. دوال مساعدة للواجهة الرسومية
    public StudentAccount getStudent(String id) {
        return repository.findById(id);
    }

    public Collection<StudentAccount> getAllStudents() {
        return repository.getAllAccounts();
    }
}