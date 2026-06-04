package devices;

import java.util.Objects;

public class StandardDevice implements Device {
    private FailingChecker failingChecker;
    private boolean on = false;

    public StandardDevice(FailingChecker failingChecker) {
        this.failingChecker = Objects.requireNonNull(failingChecker);
    }
    //...

    @Override
    public void on() throws IllegalStateException {
        if (!this.failingChecker.attemptOn()){
            throw new IllegalStateException();
        }
        this.on = true;
    }

    @Override
    public void off() {
        this.on = false;
    }

    @Override
    public boolean isOn() {
        return this.on;
    }

    @Override
    public void reset() {
        this.off();
        this.failingChecker.reset();
    }

    @Override
    public String toString() {
        return "StandardDevice{" +
                "policy=" + failingChecker.checkerName() +
                ", on=" + on +
                '}';
    }
}
