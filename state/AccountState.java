package state;
import models.StudentAccount;

public interface AccountState {
    void activate(StudentAccount acc);
    void suspend(StudentAccount acc);
    void close(StudentAccount acc);
    boolean login(StudentAccount acc);
    String getStateName();
}
