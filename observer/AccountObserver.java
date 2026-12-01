package observer;

import models.StudentAccount;

public interface AccountObserver {
    void update(String eventType, StudentAccount account); 
    
}
