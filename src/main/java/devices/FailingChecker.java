package devices;

public interface FailingChecker {
    boolean attemptOn();
    void reset();
    String checkerName();
}
