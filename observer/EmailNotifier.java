package observer;

import models.StudentAccount;

public class EmailNotifier implements AccountObserver {

    @Override
    public void update(String eventType, StudentAccount account) {
        System.out.println("[Email -> " + account.getemail() + "] مرحباً " + account.getfullName()
                + "، نعلمك بأن حالة حسابك أصبحت: " + eventType);
    }
}