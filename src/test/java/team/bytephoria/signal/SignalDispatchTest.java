package team.bytephoria.signal;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SignalDispatchTest {

    @Test
    void missingDispatchExposesPath() {
        final SignalDispatch dispatch = SignalDispatch.failed("missing.path");

        assertEquals("missing.path", dispatch.missingPath());
    }

    @Test
    void contextRejectsNull() {
        final SignalDispatch dispatch = SignalDispatch.failed("missing.path");

        assertThrows(NullPointerException.class, () -> dispatch.context(null));
    }

    @Test
    void onlyWithNoTypesDoesNotThrow() {
        final SignalDefinition definition = SignalDefinition.builder("demo")
                .component(new StubComponent(SignalType.MESSAGE))
                .build();

        final SignalDispatch dispatch = SignalDispatch.of(definition);

        assertDoesNotThrow(() -> {
            dispatch.only();
        });
    }

    @Test
    void withoutWithNoTypesDoesNotThrow() {
        final SignalDefinition definition = SignalDefinition.builder("demo")
                .component(new StubComponent(SignalType.MESSAGE))
                .build();

        final SignalDispatch dispatch = SignalDispatch.of(definition);

        assertDoesNotThrow(() -> {
            dispatch.without();
        });
    }

    @Test
    void missingDispatchIgnoresFilters() {
        final SignalDispatch dispatch = SignalDispatch.failed("missing.path");

        assertDoesNotThrow(() -> dispatch.only(SignalType.MESSAGE));
        assertDoesNotThrow(() -> dispatch.without(SignalType.MESSAGE));
        assertEquals("missing.path", dispatch.missingPath());
    }

    private record StubComponent(SignalType type) implements SignalComponent {

        @Override
            public @NotNull SignalType type() {
                return this.type;
            }

            @Override
            public void apply(final @NotNull Player player, final @NotNull SignalContext context) {
            }
        }
}
