package devices;

import java.util.HashMap;
import java.util.Map;

public class Factory {
    static DeviceManager createDeviceManager(EventReporter reporter) {
        return new DeviceManager() {
            private Map<String, Device> map = new HashMap<>();
            @Override
            public void start() {
                this.map.forEach((name, device) -> reporter.reportStarted(name));
            }

            @Override
            public void addDevice(String name, Device device) {
                this.map.put(name, device);
            }

            @Override
            public void switchOnAll() {
                this.map.forEach((name, device) -> {
                   try {
                       device.on();
                   } catch (IllegalStateException e) {
                       reporter.reportFailed(name, "unknown");
                   }
                });
            }

            @Override
            public void switchOnOne(String name) {
                try {
                    this.map.get(name).on();
                } catch (IllegalStateException e) {
                    reporter.reportFailed(name, "unknown");
                }
            }

            @Override
            public boolean isSwitchedOn(String name) {
                return this.map.get(name).isOn();
            }
        };
    }
}
