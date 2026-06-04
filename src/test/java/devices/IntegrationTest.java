package devices;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class IntegrationTest {

    private DeviceManager deviceManager;
    private Device device;
    @Mock FailingChecker checker;
    @Mock EventReporter reporter;

    @BeforeEach
    void init(){
        MockitoAnnotations.openMocks(this);
        this.deviceManager = Factory.createDeviceManager(reporter);
        this.device = spy(new StandardDevice(checker));
        this.deviceManager.addDevice("dev-0", this.device);
    }

    @Test
    void managerCorrectlyReportsADeviceFailure() {
        when(this.checker.attemptOn()).thenReturn(false);
        this.deviceManager.start();
        this.deviceManager.switchOnAll();
        assertFalse(this.deviceManager.isSwitchedOn("dev-0"));

        verify(this.device).on();
        verify(this.checker).attemptOn();
        verify(this.reporter).reportStarted("dev-0");
        verify(this.reporter).reportFailed(eq("dev-0"), anyString());
    }
}