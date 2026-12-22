package sh.aki.japanesechat.convert;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RestTest {

    @Test
    void restsAfterFailuresInARow() {
        Rest rest = new Rest(2, 1000);
        rest.failed(0);
        assertFalse(rest.resting(1));
        rest.failed(1);
        assertTrue(rest.resting(2));
        assertFalse(rest.resting(1001));
        rest.failed(1001);
        assertTrue(rest.resting(1500));
    }

    @Test
    void anAnswerStartsOver() {
        Rest rest = new Rest(2, 1000);
        rest.failed(0);
        rest.worked();
        rest.failed(1);
        assertFalse(rest.resting(2));
    }
}
