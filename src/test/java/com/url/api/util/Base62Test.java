package com.url.api.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class Base62Test {
    @Test
    void testEncodeDecodeZero() {
        long value = 0L;
        String encoded = Base62.encode(value);
        assertEquals("0", encoded);
        long decoded = Base62.decode(encoded);
        assertEquals(value, decoded);
    }

    @Test
    void testEncodeDecodePositiveNumbers() {
        long[] testValues = {1L, 10L, 123L, 9999L, 123456789L, Long.MAX_VALUE};
        for (long value : testValues) {
            String encoded = Base62.encode(value);
            long decoded = Base62.decode(encoded);
            assertEquals(value, decoded, "Failed for value: " + value);
        }
    }

    @Test
    void testEncodeDecodeRandom() {
        for (int i = 0; i < 1000; i++) {
            long value = (long) (Math.random() * Long.MAX_VALUE);
            String encoded = Base62.encode(value);
            long decoded = Base62.decode(encoded);
            assertEquals(value, decoded, "Failed for value: " + value);
        }
    }

    @Test
    void testDecodeInvalidCharacter() {
        assertThrows(IllegalArgumentException.class, () -> Base62.decode("!@#"));
    }
}

