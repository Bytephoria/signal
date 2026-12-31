package team.bytephoria.signal;

import net.kyori.adventure.audience.Audience;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SignalDefinitionTest {

    @Test
    void constructorRejectsNullPath() {
        assertThrows(NullPointerException.class, () -> new SignalDefinition(null, Map.of()));
    }

    @Test
    void constructorCopiesComponents() {
        final Map<SignalType, SignalComponent> components = new HashMap<>();
        components.put(SignalType.MESSAGE, new StubComponent(SignalType.MESSAGE));

        final SignalDefinition definition = new SignalDefinition("test.path", components);
        components.clear();

        assertTrue(definition.component(SignalType.MESSAGE).isPresent());
        assertEquals("test.path", definition.path());
    }

    @Test
    void builderCreatesDefinition() {
        final SignalDefinition definition = SignalDefinition.builder("demo")
                .component(new StubComponent(SignalType.SOUND))
                .component(new StubComponent(SignalType.MESSAGE))
                .build();

        assertTrue(definition.has(SignalType.SOUND));
        assertTrue(definition.has(SignalType.MESSAGE));
        assertTrue(definition.component(SignalType.SOUND).isPresent());
        assertTrue(definition.component(SignalType.MESSAGE).isPresent());
        assertEquals(2, definition.types().size());
    }

    private static final class StubComponent implements SignalComponent {

        private final SignalType type;

        private StubComponent(final SignalType type) {
            this.type = type;
        }

        @Override
        public @NotNull SignalType type() {
            return this.type;
        }

        @Override
        public void apply(final @NotNull Audience audience, final @NotNull SignalContext context) {
        }
    }
}
