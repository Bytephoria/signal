package team.bytephoria.signal;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SignalManagerTest {

    @Test
    void buildRequiresSource() {
        assertThrows(NullPointerException.class, () -> SignalManager.builder().build());
    }

    @Test
    void containsReturnsTrueForLoadedDefinition() {
        final SignalManager manager = SignalManager.builder()
                .source(() -> Map.of("demo", SignalDefinition.builder("demo").build()))
                .build();

        assertTrue(manager.contains("demo"));
        assertFalse(manager.contains("missing"));
    }

    @Test
    void ofReturnsFailedDispatchForMissingPath() {
        final SignalManager manager = SignalManager.builder()
                .source(Map::of)
                .build();

        final SignalDispatch dispatch = manager.of("missing");

        assertNotNull(dispatch.missingPath());
    }
}
