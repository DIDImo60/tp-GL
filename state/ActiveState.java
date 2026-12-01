package state;

import logger.AuditLogger;
import models.StudentAccount;
import observer.AccountEventManager;

// Pattern: State - Role: Concrete State (ACTIVE)
public class ActiveState implements AccountState {

    @Override
    public void activate(StudentAccount account) {
        AuditLogger.getInstance().log("تنبيه: الحساب مفعّل مسبقاً.");
    }

    @Override
    public void suspend(StudentAccount account) {
        account.setState(new SuspendedState());
        AccountEventManager.getInstance().notifyObservers("SUSPEND", account);
    }

    @Override
    public void close(StudentAccount account) {
        account.setState(new ClosedState());
AccountEventManager.getInstance().notifyObservers("CLOSE", account);    }

    @Override
    public boolean login(StudentAccount account) {
        AuditLogger.getInstance().log("مرحباً " + account.getfullName() + "، تم تسجيل الدخول بنجاح.");
        return true;
    }

    @Override
    public String getStateName() {
        return "ACTIVE";
    }
}