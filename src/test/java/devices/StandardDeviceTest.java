package devices;

import java.util.stream.IntStream;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class StandardDeviceTest {

    private Device device;

    @Test
    @DisplayName("Device must specify a strategy")
    void testNonNullStrategy() {
        assertThrows(NullPointerException.class, () -> new StandardDevice(null));
    }

    @Nested
    class ShowcaseDummies {
        @Test
        @DisplayName("Device is initially off")
        void testInitiallyOff() {
            // an unused reference, a sort of "empty implementation"
            FailingChecker dummyFailingChecker = mock(FailingChecker.class);
            device = new StandardDevice(dummyFailingChecker);
            // checking that a device is on will not affect the strategy
            assertFalse(device.isOn());
        }
    }

    @Nested
    class ShowcaseStubs {
        private FailingChecker stubFailingChecker;

        @BeforeEach
        void init(){
            this.stubFailingChecker = mock(FailingChecker.class);
            device = new StandardDevice(this.stubFailingChecker);
        }

        @Test
        @DisplayName("Device can be switched on")
        void testCanBeSwitchedOn() {
            // stubbing the test double, indicating "default behaviour"
            when(this.stubFailingChecker.attemptOn()).thenReturn(true);
            device.on();
            assertTrue(device.isOn());
        }

        @Test
        @DisplayName("Device won't switch on if failing")
        void testWontSwitchOn() {
            // multiple stubbing
            when(this.stubFailingChecker.attemptOn()).thenReturn(false);
            when(this.stubFailingChecker.checkerName()).thenReturn("mock");
            assertThrows(IllegalStateException.class, () -> device.on());
            assertEquals("StandardDevice{policy=mock, on=false}", device.toString());
        }
    }

    @Nested
    class ShowcaseFakes {
        private FailingChecker fakeFailingChecker;

        @BeforeEach
        void init(){
            this.fakeFailingChecker = mock(FailingChecker.class);
            device = new StandardDevice(this.fakeFailingChecker);
            // faking is more than stubbing: this object pretends to be the real one
            when(this.fakeFailingChecker.attemptOn()).thenReturn(true, true, false);
            when(this.fakeFailingChecker.checkerName()).thenReturn("mock");
        }

        @Test
        @DisplayName("Device switch on and off until failing")
        void testSwitchesOnAndOff() {
            IntStream.range(0, 2).forEach(i -> {
                device.on();
                assertTrue(device.isOn());
                device.off();
                assertFalse(device.isOn());
            });
            assertThrows(IllegalStateException.class, () -> device.on());
        }
    }

    @Nested
    class ShowcaseSpies {
        private FailingChecker spyFailingChecker;

        @BeforeEach
        void init(){
            // the spy is essentially a proxy to the DOC, used to capture events
            this.spyFailingChecker = spy(new RandomChecker());
            device = new StandardDevice(this.spyFailingChecker);
        }

        @Test
        @DisplayName("AttemptOn is called as expected")
        void testReset() {
            device.isOn();
            // no interactions with the spy yet
            verifyNoInteractions(this.spyFailingChecker);
            try{
                device.on();
            } catch (IllegalStateException e){}
            // has attemptOn been called?
            verify(this.spyFailingChecker).attemptOn();
            device.reset();
            // have at least two method invocations be made?
            assertEquals(2,
                Mockito.mockingDetails(this.spyFailingChecker).getInvocations().size());
            //  Mockito.mockingDetails gives very powerful mechanisms...
        }
    }

    @Nested
    class ShowcaseMocks {
        private FailingChecker mockFailingChecker;

        @BeforeEach
        void init(){
            this.mockFailingChecker = spy(FailingChecker.class);
            device = new StandardDevice(this.mockFailingChecker);
            // the mock is a TD used to check you are collaborating as expected
            when(mockFailingChecker.attemptOn()).thenReturn(true, true, false);
            when(mockFailingChecker.checkerName()).thenReturn("mock");
        }

        @Test
        @DisplayName("attemptOn is called as expected")
        void testAttemptOn() {
            verify(this.mockFailingChecker, times(0)).attemptOn();
            device.on();
            verify(this.mockFailingChecker, times(1)).attemptOn();
            assertTrue(device.isOn());

            device.off();
            verify(this.mockFailingChecker, times(1)).attemptOn();
            device.on();
            verify(this.mockFailingChecker, times(2)).attemptOn();
            assertTrue(device.isOn());

            device.off();
            verify(this.mockFailingChecker, times(2)).attemptOn();
            assertThrows(IllegalStateException.class, () -> device.on());
            verify(this.mockFailingChecker, times(3)).attemptOn();
        }
    }
}