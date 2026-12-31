package team.bytephoria.signal;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Immutable definition of a signal identified by a path.
 *
 * <p>A definition groups one or more {@link SignalComponent}s by their {@link SignalType}.
 * Each type can appear at most once; adding another component of the same type replaces
 * the previous one.
 */
public final class SignalDefinition {

    private final String path;
    private final Map<SignalType, SignalComponent> components;

    public SignalDefinition(
            final @NotNull String path,
            final @NotNull Map<SignalType, SignalComponent> components
    ) {
        this.path = Objects.requireNonNull(path, "path");
        this.components = Map.copyOf(components);
    }

    /**
     * Returns the component for the given type as the expected concrete implementation.
     *
     * <p>This is a typed convenience overload for callers that need direct access to a
     * specific component implementation without manual casting. If the type is not present
     * or the stored component is not an instance of {@code componentClass}, an empty
     * optional is returned.
     *
     * @param type the signal type to look up
     * @param componentClass the expected component class
     * @param <C> the component type
     * @return an optional containing the typed component, or empty if unavailable
     */
    public <C extends SignalComponent> @NotNull Optional<C> component(
            final @NotNull SignalType type,
            final @NotNull Class<C> componentClass
    ) {
        final SignalComponent component = this.components.get(type);
        if (!componentClass.isInstance(component)) {
            return Optional.empty();
        }
        return Optional.of(componentClass.cast(component));
    }

    /**
     * Returns the dot-notation path that identifies this signal.
     *
     * @return the signal path
     */
    public String path() {
        return this.path;
    }

    /**
     * Checks whether this definition contains a component for the given type.
     *
     * @param type the signal type to look up
     * @return {@code true} if a component is configured for the type
     */
    public boolean has(final @NotNull SignalType type) {
        return this.components.containsKey(type);
    }

    /**
     * Returns the component configured for the given type.
     *
     * @param type the signal type to look up
     * @return an optional containing the component, or empty if none is configured
     */
    public @NotNull Optional<SignalComponent> component(final @NotNull SignalType type) {
        return Optional.ofNullable(this.components.get(type));
    }

    /**
     * Returns the signal types configured in this definition.
     *
     * @return an unmodifiable view of the configured types
     */
    public @NotNull Set<SignalType> types() {
        return this.components.keySet();
    }

    /**
     * Creates a new builder for a signal definition.
     *
     * @param path the dot-notation path that identifies the signal
     * @return a new builder instance
     */
    public static @NotNull Builder builder(final @NotNull String path) {
        return new Builder(path);
    }

    public static final class Builder {

        private final String path;
        private final Map<SignalType, SignalComponent> components = new EnumMap<>(SignalType.class);

        private Builder(final @NotNull String path) {
            this.path = path;
        }

        /**
         * Adds a component to this definition.
         *
         * <p>If a component of the same {@link SignalType} was already added, it is replaced.
         *
         * @param component the component to add
         * @return this builder
         */
        @Contract("_ -> this")
        public @NotNull Builder component(final @NotNull SignalComponent component) {
            this.components.put(component.type(), component);
            return this;
        }

        /**
         * Builds an immutable {@link SignalDefinition} with the configured components.
         *
         * @return a new signal definition
         */
        public @NotNull SignalDefinition build() {
            return new SignalDefinition(this.path, Map.copyOf(this.components));
        }
    }
}
