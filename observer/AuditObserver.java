package observer;

import models.StudentAccount;
import logger.AuditLogger;

public class AuditObserver implements AccountObserver {
    @Override 
    public void update(String eventType, StudentAccount account){
        AuditLogger.getInstance().log("حدث [" + eventType + "] للحساب: " + account.getid() + " (" + account.getfullName() + ")");
    }
    
}
