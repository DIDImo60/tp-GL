package observer;

import models.StudentAccount;
import java.util.ArrayList;
import java.util.List;

public class AccountEventManager {

    private static AccountEventManager instance;
    private final List<AccountObserver> observers = new ArrayList<>();

    private AccountEventManager() {}

    public static synchronized AccountEventManager getInstance() {
        if (instance == null) {
            instance = new AccountEventManager();
        }
        return instance;
    }

    public void addObserver(AccountObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(AccountObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(String eventType, StudentAccount account) {
        for (AccountObserver observer : observers) {
            observer.update(eventType, account);
        }
    }
}