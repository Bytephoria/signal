package team.bytephoria.signal;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;

public final class SignalManager {

    private final Map<String, SignalDefinition> definitions;
    private SignalManager(final @NotNull SignalSource signalSource) {
        this.definitions = signalSource.load();
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public @NotNull SignalDispatch of(final @NotNull String path) {
        final SignalDefinition definition = this.definitions.get(path);
        if (definition == null) {
            return SignalDispatch.failed(path);
        }

        return SignalDispatch.of(definition);
    }

    public boolean contains(final @NotNull String path) {
        return this.definitions.containsKey(path);
    }

    public void send(final @NotNull Player player, final @NotNull String path) {
        this.of(path).send(player);
    }

    public void send(final @NotNull Player player, final @NotNull String path, final @NotNull SignalContext context) {
        this.of(path).context(context).send(player);
    }

    public void send(final @NotNull Collection<? extends Player> players, final @NotNull String path) {
        this.of(path).send(players);
    }

    public void send(final @NotNull Collection<? extends Player> players, final @NotNull String path, final @NotNull SignalContext context) {
        this.of(path).context(context).send(players);
    }

    public static final class Builder {

        private SignalSource signalSource;

        private Builder() {
            this.signalSource = null;
        }

        @Contract("_ -> this")
        public @NotNull Builder source(final @NotNull SignalSource source) {
            this.signalSource = source;
            return this;
        }

        public @NotNull SignalManager build() {
            Objects.requireNonNull(this.signalSource, "'source' must not be null");
            return new SignalManager(this.signalSource);
        }
    }
}
