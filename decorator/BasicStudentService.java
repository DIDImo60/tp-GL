package decorator;

import models.StudentAccount;

public class BasicStudentService implements StudentService {

    private final StudentAccount acc;

    public BasicStudentService(StudentAccount acc){
        this.acc = acc;
    }

    @Override 
    public String getDescription(){
        return "حساب الطالب [" + acc.getid() + " - " + acc.getfullName() + "] | الخدمات: الأساسية فقط";
    }
    
}
