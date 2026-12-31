package team.bytephoria.signal;

import net.kyori.adventure.audience.Audience;
import org.jetbrains.annotations.NotNull;

/**
 * A single deliverable piece of a signal (for example a chat message, title, sound, or effect).
 *
 * <p>Implementations define how a specific {@link SignalType} is applied to an
 * {@link Audience}. Custom components can be registered by building {@link SignalDefinition}s
 * programmatically or by extending the configurate module.
 */
public interface SignalComponent {

    /**
     * Returns the signal type represented by this component.
     *
     * <p>The type is used as the component key inside a {@link SignalDefinition} and as the
     * filter key in {@link SignalDispatch#only(SignalType...)} / {@link SignalDispatch#without(SignalType...)}.
     *
     * @return the component type
     */
    @NotNull SignalType type();

    /**
     * Applies this component to the given audience.
     *
     * <p>Implementations may render text using the provided {@link SignalContext} and may
     * ignore the audience when the target is not compatible with the component's delivery
     * mechanism.
     *
     * @param audience the recipient audience
     * @param context the placeholder context for rendering dynamic content
     */
    void apply(
            final @NotNull Audience audience,
            final @NotNull SignalContext context
    );

}
