package state;

import models.StudentAccount;
import observer.AccountEventManager;
import logger.AuditLogger;

// Pattern: State - Role: Concrete State (SUSPENDED)
public class SuspendedState implements AccountState {

    @Override
    public void activate(StudentAccount account) {
        account.setState(new ActiveState());
        AccountEventManager.getInstance().notifyObservers("ACTIVATED", account);
    }

    @Override
    public void suspend(StudentAccount account) {
        AuditLogger.getInstance().log("تنبيه: الحساب معلّق مسبقاً.");
    }

    @Override
    public void close(StudentAccount account) {
        account.setState(new ClosedState());
       AccountEventManager.getInstance().notifyObservers("CLOSE", account);
    }

    @Override
    public boolean login(StudentAccount account) {
        AuditLogger.getInstance().log("مرفوض: لا دخول لحساب معلّق (SUSPENDED).");
        return false;
    }

    @Override
    public String getStateName() {
        return "SUSPENDED";
    }
}
