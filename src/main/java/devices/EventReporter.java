package devices;

public interface EventReporter {
    void reportStarted(String deviceName);
    void reportFailed(String deviceName, String reason);
}
