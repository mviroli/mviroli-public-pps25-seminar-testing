package devices;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DeviceUnitTest {

    private Device device;
    @Mock FailingChecker checker;

    @BeforeEach
    void init(){
        MockitoAnnotations.openMocks(this);
        this.device = new StandardDevice(checker);
    }

    @Test
    void strategyShouldNotBeNull() {
        assertThrows(NullPointerException.class, () -> new StandardDevice(null));
    }

    @Test
    void initiallyOff() {
        assertFalse(device.isOn());
        verifyNoInteractions(checker);
    }

    @Test
    void canBeSwitchedOn() {
        when(checker.attemptOn()).thenReturn(true);
        device.on();
        verify(checker).attemptOn();
        assertTrue(device.isOn());
    }

    @Test
    void switchOnMayFail() {
        when(checker.attemptOn()).thenReturn(false);
        assertThrows(IllegalStateException.class, () -> device.on());
        verify(checker).attemptOn();
    }
}