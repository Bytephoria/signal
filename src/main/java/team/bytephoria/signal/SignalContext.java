package team.bytephoria.signal;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class SignalContext {

    private static final SignalContext EMPTY = new SignalContext(Map.of());

    private final String[] keys;
    private final String[] values;
    private final int mask;
    private final boolean empty;

    private SignalContext(final @NotNull Map<String, String> placeholders) {
        this.empty = placeholders.isEmpty();

        // potencia de 2 con al menos 4x huecos: casi no hay colisiones
        final int capacity = Integer.highestOneBit(Math.max(1, placeholders.size()) * 4 - 1) << 1;
        this.keys = new String[capacity];
        this.values = new String[capacity];
        this.mask = capacity - 1;

        for (final Map.Entry<String, String> entry : placeholders.entrySet()) {
            final String key = entry.getKey();
            int slot = spread(key.hashCode()) & this.mask;
            while (this.keys[slot] != null) {
                slot = (slot + 1) & this.mask;
            }
            this.keys[slot] = key;
            this.values[slot] = Objects.requireNonNull(entry.getValue());
        }
    }

    public static @NotNull SignalContext empty() {
        return EMPTY;
    }

    public static @NotNull SignalContext of(final @NotNull String key, final @NotNull String value) {
        return builder().placeholder(key, value).build();
    }

    public static @NotNull SignalContext of(final @NotNull String @NotNull ... placeholders) {
        return builder().placeholders(placeholders).build();
    }

    public static @NotNull SignalContext of(final @NotNull Map<String, String> placeholders) {
        return builder().placeholders(placeholders).build();
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    private static int spread(final int hash) {
        return hash ^ (hash >>> 16);
    }

    public @NotNull String resolve(final @NotNull String raw) {
        if (this.empty) {
            return raw;
        }

        int open = raw.indexOf('{');
        if (open < 0) {
            return raw;
        }

        final int length = raw.length();
        StringBuilder output = null; // solo se crea si hay algo que reemplazar
        int copied = 0;

        do {
            int hash = 0;
            int end = open + 1;

            for (; end < length; end++) {
                final char current = raw.charAt(end);
                if (current == '}') {
                    break;
                }
                if (current == '{') {
                    open = end;
                    hash = 0;
                } else {
                    hash = 31 * hash + current; // igual que String.hashCode
                }
            }

            if (end >= length) {
                break;
            }

            final String value = this.find(raw, open + 1, end - open - 1, hash);
            if (value != null) {
                if (output == null) {
                    output = new StringBuilder(length + 32);
                }
                output.append(raw, copied, open).append(value);
                copied = end + 1;
            }

            open = raw.indexOf('{', end + 1);
        } while (open >= 0);

        return output == null ? raw : output.append(raw, copied, length).toString();
    }

    private @Nullable String find(final String raw, final int from, final int length, final int hash) {
        int slot = spread(hash) & this.mask;
        for (String key; (key = this.keys[slot]) != null; slot = (slot + 1) & this.mask) {
            if (key.length() == length && raw.regionMatches(from, key, 0, length)) {
                return this.values[slot];
            }
        }
        return null;
    }

    public static final class Builder {

        private final Map<String, String> placeholders;

        private Builder() {
            this.placeholders = new HashMap<>();
        }

        @Contract("_ -> this")
        public @NotNull Builder placeholders(final @NotNull String @NotNull ... placeholders) {
            final int arrayLength = placeholders.length;
            for (int i = 0; i + 1 < arrayLength; i += 2) {
                this.placeholders.put(placeholders[i], placeholders[i + 1]);
            }

            return this;
        }

        @Contract("_ -> this")
        public @NotNull Builder placeholders(final @NotNull List<String> placeholders) {
            return this.placeholders(placeholders.toArray(String[]::new));
        }

        @Contract("_ -> this")
        public @NotNull Builder placeholders(final @NotNull Map<String, String> placeholders) {
            this.placeholders.putAll(placeholders);
            return this;
        }

        @Contract("_, _ -> this")
        public @NotNull Builder placeholder(final @NotNull String key, final @NotNull String value) {
            this.placeholders.put(key, value);
            return this;
        }

        @Contract("_, _ -> this")
        public @NotNull Builder placeholder(final @NotNull String key, final int value) {
            this.placeholders.put(key, Integer.toString(value));
            return this;
        }

        public @NotNull SignalContext build() {
            return new SignalContext(this.placeholders); // la tabla ya es una copia
        }
    }
}