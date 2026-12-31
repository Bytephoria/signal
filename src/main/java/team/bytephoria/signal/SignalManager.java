package team.bytephoria.signal;

import net.kyori.adventure.audience.Audience;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;

/**
 * Central entry point for resolving and sending configured signals.
 *
 * <p>A {@code SignalManager} holds the signal definitions loaded from a {@link SignalSource}
 * and exposes convenience methods to dispatch them by path.
 */
public final class SignalManager {

    private final Map<String, SignalDefinition> definitions;

    private SignalManager(final @NotNull SignalSource signalSource) {
        this.definitions = signalSource.load();
    }

    /**
     * Creates a new builder for configuring a {@link SignalManager}.
     *
     * @return a new builder instance
     */
    public static @NotNull Builder builder() {
        return new Builder();
    }

    /**
     * Resolves the signal definition registered under the given path.
     *
     * <p>If no definition exists for the path, this returns a missing dispatch whose
     * {@link SignalDispatch#isMissing()} method returns {@code true} and whose send operations
     * are no-ops. This allows callers to handle missing signals explicitly without exceptions.
     *
     * @param path the dot-notation signal path
     * @return a dispatch for the resolved signal, or a missing dispatch
     */
    public @NotNull SignalDispatch of(final @NotNull String path) {
        final SignalDefinition definition = this.definitions.get(path);
        if (definition == null) {
            return SignalDispatch.failed(path);
        }

        return SignalDispatch.of(definition);
    }

    /**
     * Checks whether a signal definition is registered for the given path.
     *
     * @param path the dot-notation signal path
     * @return {@code true} if a definition exists for the path
     */
    public boolean contains(final @NotNull String path) {
        return this.definitions.containsKey(path);
    }

    /**
     * Sends the signal at the given path to an audience.
     *
     * <p>This is a convenience shortcut for {@code of(path).send(audience)}.
     *
     * @param audience the recipient audience
     * @param path the dot-notation signal path
     */
    public void send(final @NotNull Audience audience, final @NotNull String path) {
        this.of(path).send(audience);
    }

    /**
     * Sends the signal at the given path to an audience using a placeholder context.
     *
     * <p>This is a convenience shortcut for
     * {@code of(path).context(context).send(audience)}.
     *
     * @param audience the recipient audience
     * @param path the dot-notation signal path
     * @param context the placeholder context used to render message content
     */
    public void send(final @NotNull Audience audience, final @NotNull String path, final @NotNull SignalContext context) {
        this.of(path).context(context).send(audience);
    }

    /**
     * Sends the signal at the given path to multiple audiences.
     *
     * <p>This is a convenience shortcut for {@code of(path).send(audiences)}.
     *
     * @param audiences the recipient audiences
     * @param path the dot-notation signal path
     */
    public void send(final @NotNull Collection<? extends Audience> audiences, final @NotNull String path) {
        this.of(path).send(audiences);
    }

    /**
     * Sends the signal at the given path to multiple audiences using a placeholder context.
     *
     * <p>This is a convenience shortcut for
     * {@code of(path).context(context).send(audiences)}.
     *
     * @param audiences the recipient audiences
     * @param path the dot-notation signal path
     * @param context the placeholder context used to render message content
     */
    public void send(final @NotNull Collection<? extends Audience> audiences, final @NotNull String path, final @NotNull SignalContext context) {
        this.of(path).context(context).send(audiences);
    }

    public static final class Builder {

        private SignalSource signalSource;

        private Builder() {
            this.signalSource = null;
        }

        /**
         * Sets the source that provides signal definitions for this manager.
         *
         * @param source the signal source to load definitions from
         * @return this builder
         */
        @Contract("_ -> this")
        public @NotNull Builder source(final @NotNull SignalSource source) {
            this.signalSource = source;
            return this;
        }

        /**
         * Builds a {@link SignalManager} by loading definitions from the configured source.
         *
         * @return a new signal manager
         * @throws NullPointerException if no source was configured
         */
        public @NotNull SignalManager build() {
            Objects.requireNonNull(this.signalSource, "'source' must not be null");
            return new SignalManager(this.signalSource);
        }
    }
}
