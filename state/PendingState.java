package state;

import models.StudentAccount;
import observer.AccountEventManager;
import logger.AuditLogger;

// Pattern: State - Role: Concrete State (PENDING)
public class PendingState implements AccountState {

    @Override
    public void activate(StudentAccount account) {
        account.setState(new ActiveState());
        AccountEventManager.getInstance().notifyObservers("ACTIVATED", account);
    }

    @Override
    public void suspend(StudentAccount account) {
        AuditLogger.getInstance().log("خطأ: لا يمكن تعليق حساب لم يُفعّل بعد (PENDING).");
    }

    @Override
    public void close(StudentAccount account) {
        account.setState(new ClosedState());
        AccountEventManager.getInstance().notifyObservers("CLOSE", account);
    }

    @Override
    public boolean login(StudentAccount account) {
        AuditLogger.getInstance().log("مرفوض: الحساب في انتظار التفعيل (PENDING).");
        return false;
    }

    @Override
    public String getStateName() {
        return "PENDING";
    }
}