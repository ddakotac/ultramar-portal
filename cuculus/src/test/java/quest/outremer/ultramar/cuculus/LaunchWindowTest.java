package quest.outremer.ultramar.cuculus;

import org.junit.Test;
import static org.junit.Assert.*;

public class LaunchWindowTest {
    @Test public void fourLaunchesAllowedFifthBlocked() {
        LaunchWindow state = new LaunchWindow(0, 0, false);
        for (int i = 0; i < 4; i++) {
            state = state.next(1000 + i * 100);
            assertFalse(state.blocked);
            assertEquals(i + 1, state.count);
        }
        assertTrue(state.next(1500).blocked);
    }

    @Test public void newWindowAtBoundary() {
        LaunchWindow state = new LaunchWindow(1000, 4, false);
        LaunchWindow next = state.next(21000);
        assertFalse(next.blocked);
        assertEquals(1, next.count);
        assertEquals(21000L, next.startMs);
    }

    @Test public void clockRollbackResetsWindow() {
        LaunchWindow next = new LaunchWindow(1000, 4, false).next(500);
        assertFalse(next.blocked);
        assertEquals(1, next.count);
    }

    @Test public void blockStaysUntilExplicitReset() {
        LaunchWindow state = new LaunchWindow(1000, 4, true);
        assertSame(state, state.next(1000000));
    }
}
