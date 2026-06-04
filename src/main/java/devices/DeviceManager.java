package devices;

public interface DeviceManager {
    void start();
    void addDevice(String name, Device device);
    void switchOnAll();
    void switchOnOne(String name);
    boolean isSwitchedOn(String name);
}
