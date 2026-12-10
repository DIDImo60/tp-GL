package models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import composite.UniversityComponent;
import decorator.BasicStudentService;
import decorator.DynamicServiceDecorator;
import decorator.StudentService;
import state.*;

public class StudentAccount implements Cloneable, UniversityComponent{
    
    //اجباري
    private String id, fullName, email;
    //اختياري

    private String phone, level, major;
    private Boolean scholship;
    private List<String> courses;
    private AccountState state ;
    private StudentService serviceProfile;

    
    //منشئ مع builder
    StudentAccount (StudentAccountBuilder builder){
        this.id = builder.id;
        this.fullName = builder.fullName;
        this.email = builder.email;
        this.phone = builder.phone;
        this.level = builder.level;
        this.major = builder.major;
        this.scholship = builder.scholship;
        this.courses = builder.courses;
        this.state = new PendingState();
        this.serviceProfile = new BasicStudentService(this);
    }
    
    // منشئ خاص يُستخدم للاستنساخ العميق (Deep Copy)
    private StudentAccount(StudentAccount target) {
        if (target != null) {
            this.id = target.id;
            this.fullName = target.fullName;
            this.email = target.email;
            this.phone = null;
            this.level = target.level;
            this.major = target.major;
            this.scholship = target.scholship;
            this.courses = new ArrayList<>(target.courses);
        }
    }

    //colne
    @Override
    public StudentAccount clone() {
        return new StudentAccount(this);
    }
    //getting
    public String getid(){return this.id;}
    public String getfullName(){return this.fullName;}
    public String getemail(){return this.email;}
    public String getphone(){return this.phone;}
    public String getlevel(){return this.level;}
    public String getmajor(){return this.major;}
    public Boolean getscholship(){return this.scholship;}
    public List<String> getcourses(){return Collections.unmodifiableList(courses);}
    public String getStatu() {return this.state.getStateName();}
    public String getServicesDescription() {
    return this.serviceProfile.getDescription();
}

    //setting
    public void setid(String id){this.id = id;}
    public void setfullName(String fullName){this.fullName = fullName;}
    public void setemail(String email){ this.email = email;}
    public void setphone(String phone){ this.phone = phone;}
    public void setlevel(String level){ this.level = level;}
    public void setmajor(String major){ this.major = major;}
    public void setscholship(Boolean scholship){this.scholship = scholship;}
    public void setcourses(List<String> course){courses = course;}
    public void setState(AccountState state) { this.state = state;}

    //اظهار نعلومات على شكل نص
    @Override
    public String toString() {
        return "StudentAccount{" +
                "id='" + id + '\'' +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", level='" + level + '\'' +
                ", major='" + major + '\'' +
                ", courses=" + courses +
                '}';
    }

    @Override 
    public String getName(){return this.fullName;}

    @Override 
    public int getAccountCount(){return 1;}

    // تفويض العمليات للحالة الحالية
    public void activate() {state.activate(this);}
    public void suspend() {state.suspend(this);}
    public void close() {state.close(this);}
    public boolean login() {return state.login(this);}
    
    // دالة لإضافة خدمة جديدة
    public void addService(String serviceName) {
    this.serviceProfile = new DynamicServiceDecorator(this.serviceProfile, serviceName);
}
}