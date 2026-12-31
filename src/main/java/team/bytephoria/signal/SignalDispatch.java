package team.bytephoria.signal;

import net.kyori.adventure.audience.Audience;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * A prepared signal delivery operation for a resolved {@link SignalDefinition}.
 *
 * <p>A dispatch can be customized before sending by providing a {@link SignalContext} and/or
 * filtering which signal types are delivered. Missing dispatches are safe to use: all send
 * operations become no-ops, allowing callers to avoid null checks when a path is optional.
 */
public final class SignalDispatch {

    private final SignalDefinition definition;
    private final String missingPath;

    private SignalContext context = SignalContext.empty();
    private Set<SignalType> only;

    private SignalDispatch(
            final @Nullable SignalDefinition definition,
            final @Nullable String missingPath
    ) {
        this.definition = definition;
        this.missingPath = missingPath;
        this.only = definition != null ? definition.types() : Set.of();
    }

    static @NotNull SignalDispatch of(final @NotNull SignalDefinition definition) {
        return new SignalDispatch(definition, null);
    }

    static @NotNull SignalDispatch failed(final @NotNull String path) {
        return new SignalDispatch(null, path);
    }

    /**
     * Sets the placeholder context used when rendering this signal.
     *
     * <p>The context is applied to text-based components when they are rendered. If this
     * method is not called, an empty context is used.
     *
     * @param context the placeholder context
     * @return this dispatch for chaining
     * @throws NullPointerException if {@code context} is {@code null}
     */
    @Contract("_ -> this")
    public @NotNull SignalDispatch context(final @NotNull SignalContext context) {
        this.context = Objects.requireNonNull(context, "context");
        return this;
    }

    /**
     * Restricts this dispatch to only the specified signal types.
     *
     * <p>Only types present in both this filter and the underlying definition will be sent.
     * Passing no types disables all signal output for this dispatch.
     *
     * @param types the signal types to keep
     * @return this dispatch for chaining
     */
    @Contract("_ -> this")
    public @NotNull SignalDispatch only(final @NotNull SignalType @NotNull ... types) {
        if (this.definition == null) {
            return this;
        }

        if (types.length == 0) {
            this.only = EnumSet.noneOf(SignalType.class);
            return this;
        }

        this.only = EnumSet.copyOf(Arrays.asList(types));
        return this;
    }

    /**
     * Excludes the specified signal types from this dispatch.
     *
     * <p>This filter is applied against the definition's available types. Passing no types
     * leaves the dispatch unchanged.
     *
     * @param types the signal types to exclude
     * @return this dispatch for chaining
     */
    @Contract("_ -> this")
    public @NotNull SignalDispatch without(final @NotNull SignalType @NotNull ... types) {
        if (this.definition == null || types.length == 0) {
            return this;
        }

        final Set<SignalType> excluded = EnumSet.copyOf(Arrays.asList(types));
        this.only = this.definition.types().stream()
                .filter(type -> !excluded.contains(type))
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(SignalType.class)));

        return this;
    }

    /**
     * Returns whether this dispatch refers to a signal path that could not be resolved.
     *
     * @return {@code true} if the signal definition is missing
     */
    public boolean isMissing() {
        return this.definition == null;
    }

    /**
     * Returns the unresolved signal path when this dispatch is missing.
     *
     * @return the missing path, or {@code null} if this dispatch is valid
     */
    public @Nullable String missingPath() {
        return this.missingPath;
    }

    /**
     * Sends the selected signal components to an audience.
     *
     * <p>If this dispatch is missing, the call is ignored. Each selected component is
     * applied in order using the configured {@link SignalContext}.
     *
     * @param audience the recipient audience
     */
    public void send(final @NotNull Audience audience) {
        if (this.definition == null) {
            return;
        }

        for (final SignalType signalType : this.only) {
            this.definition.component(signalType)
                    .ifPresent(component -> component.apply(audience, this.context));
        }
    }

    /**
     * Sends the selected signal components to multiple audiences.
     *
     * <p>This is equivalent to calling {@link #send(Audience)} for each audience.
     *
     * @param audiences the recipient audiences
     */
    public void send(final @NotNull Collection<? extends Audience> audiences) {
        audiences.forEach(this::send);
    }

}
