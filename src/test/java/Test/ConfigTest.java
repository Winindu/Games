package Test;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class ConfigTest {

    @Test
    void testGetInstanceNotNull() {
        Config config = Config.getInstance();
        assertNotNull(config, "Config.getInstance() should never return null");
    }

    @Test
    void testSingletonReturnsSameInstance() {
        Config config1 = Config.getInstance();
        Config config2 = Config.getInstance();

        assertSame(config1, config2, "Config should always return the same singleton instance");
    }
}
