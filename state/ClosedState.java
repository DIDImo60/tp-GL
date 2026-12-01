package state;

import logger.AuditLogger;
import models.StudentAccount;
import observer.AccountEventManager;

// Pattern: State - Role: Concrete State (CLOSED)
public class ClosedState implements AccountState {

    @Override
    public void activate(StudentAccount account) {
        AccountEventManager.getInstance().notifyObservers("خطأ: الحساب مغلق نهائياً (CLOSED) ولا يمكن إعادة تفعيله.", account);  
    }

    @Override
    public void suspend(StudentAccount account) {
        AccountEventManager.getInstance().notifyObservers("خطأ: الحساب مغلق نهائياً (CLOSED) ولا يمكن إعادة تفعيله.", account);

    }

    @Override
    public void close(StudentAccount account) {
       AuditLogger.getInstance().log("تنبيه: الحساب مغلق مسبقاً.");
    }

    @Override
    public boolean login(StudentAccount account) {
        AuditLogger.getInstance().log("مرفوض: الحساب مغلق نهائياً (CLOSED).");
        return false;
    }

    @Override
    public String getStateName() {
        return "CLOSED";
    }
}