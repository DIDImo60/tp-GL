package observer;

import models.StudentAccount;
import java.util.HashMap;
import java.util.Map;

public class AdminDashboard implements AccountObserver {

    private final Map<String, Integer> eventCounts = new HashMap<>();

    @Override
    public void update(String eventType, StudentAccount account) {
        eventCounts.put(eventType, eventCounts.getOrDefault(eventType, 0) + 1);
        System.out.println("[AdminDashboard] إحصائيات الأحداث الحالية: " + eventCounts);
    }
}