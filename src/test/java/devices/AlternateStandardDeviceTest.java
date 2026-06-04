package devices;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AlternateStandardDeviceTest {

    private Device device;
    @Mock
    FailingChecker stubFailingChecker;
    @Spy
    RandomChecker spyRandomPolicy;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testMock() {
        device = new StandardDevice(this.stubFailingChecker);
        // multiple stubbing
        when(this.stubFailingChecker.attemptOn()).thenReturn(false);
        when(this.stubFailingChecker.checkerName()).thenReturn("mock");
        assertThrows(IllegalStateException.class, () -> device.on());
        assertEquals("StandardDevice{policy=mock, on=false}", device.toString());
    }

    @Test
    void testSpy() {
        device = new StandardDevice(this.spyRandomPolicy);
        // no interactions with the spy yet
        verifyNoInteractions(this.spyRandomPolicy);
        try{
            device.on();
        } catch (IllegalStateException e){}
        // has attemptOn been called?
        verify(this.spyRandomPolicy).attemptOn();
    }
}
