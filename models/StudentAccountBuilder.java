package models;

import java.util.ArrayList;
import java.util.List;


public class StudentAccountBuilder {
    
    String id;
    String fullName;
    String email;
    
    //اختياري
    String phone = null;
    String level = "l1";
    String major = "";
    Boolean scholship = false;
    List<String> courses = new ArrayList<>();

    //منشئ
    public StudentAccountBuilder(String id, String fullName, String email){
        if (id.isEmpty()) throw new IllegalArgumentException("رقم التسجيل (id) لا يجب أن يكون فارغاً");
        else if (fullName.isEmpty()) throw new IllegalArgumentException("الاسم الكامل (fullName) لا يجب أن يكون فارغاً");
        else if (!email.contains("@")) throw new IllegalArgumentException("البريد الإلكتروني (email) يجب أن يحتوي على الرمز @");
        this.id = id;
        this.fullName = fullName;
        this.email = email;
    }
    
    // تعديل القيم الاختيارية
    public StudentAccountBuilder phone(String phone){
        this.phone = phone;
        return this;
    }
    public StudentAccountBuilder level(String level){
        this.level = level;
        return this;
    }
    public StudentAccountBuilder major(String major){
        this.major = major;
        return this;
    }
    public StudentAccountBuilder scholship(Boolean scholship){
        this.scholship = scholship;
        return this;
    }
    public StudentAccountBuilder courses(List<String> courses){
        if(courses != null){
            this.courses = new ArrayList<>(courses);
        }
        return this;
    }
    public StudentAccount build(){
        return new StudentAccount(this);
    }
}
