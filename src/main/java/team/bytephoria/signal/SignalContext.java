package team.bytephoria.signal;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable placeholder context used when rendering text-based signal components.
 *
 * <p>Placeholders are resolved by replacing tokens in the form {@code {key}} with the value
 * associated with that key. Unknown placeholders are left untouched.
 */
public final class SignalContext {

    private static final SignalContext EMPTY = new SignalContext(Map.of());

    private final String[] keys;
    private final String[] values;
    private final int mask;
    private final boolean empty;

    private SignalContext(final @NotNull Map<String, String> placeholders) {
        this.empty = placeholders.isEmpty();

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

    /**
     * Returns a shared empty context with no placeholders.
     *
     * @return an empty signal context
     */
    public static @NotNull SignalContext empty() {
        return EMPTY;
    }

    /**
     * Creates a context containing a single placeholder.
     *
     * @param key the placeholder key (without braces)
     * @param value the value to substitute for the key
     * @return a new context with the given placeholder
     */
    public static @NotNull SignalContext of(final @NotNull String key, final @NotNull String value) {
        return builder().placeholder(key, value).build();
    }

    /**
     * Creates a context from alternating key/value pairs.
     *
     * <p>The arguments are read in {@code key, value, key, value...} order. If the array has
     * an odd length, the trailing key is ignored.
     *
     * @param placeholders alternating placeholder keys and values
     * @return a new context containing the provided placeholders
     */
    public static @NotNull SignalContext of(final @NotNull String @NotNull ... placeholders) {
        return builder().placeholders(placeholders).build();
    }

    /**
     * Creates a context from a placeholder map.
     *
     * @param placeholders the placeholder keys and values
     * @return a new context containing the provided placeholders
     */
    public static @NotNull SignalContext of(final @NotNull Map<String, String> placeholders) {
        return builder().placeholders(placeholders).build();
    }

    /**
     * Creates a new builder for composing a {@link SignalContext}.
     *
     * @return a new context builder
     */
    public static @NotNull Builder builder() {
        return new Builder();
    }

    private static int spread(final int hash) {
        return hash ^ (hash >>> 16);
    }

    /**
     * Resolves placeholder tokens in a raw string.
     *
     * <p>Tokens use the {@code {key}} format. When a token matches a known placeholder key,
     * it is replaced with its value. Unknown tokens and malformed/unclosed braces are left
     * as-is.
     *
     * @param raw the raw input string
     * @return the resolved string, or the original string when no replacements are needed
     */
    public @NotNull String resolve(final @NotNull String raw) {
        if (this.empty) {
            return raw;
        }

        int open = raw.indexOf('{');
        if (open < 0) {
            return raw;
        }

        final int length = raw.length();
        StringBuilder output = null;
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
                    hash = 31 * hash + current;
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

        /**
         * Adds alternating key/value placeholder pairs.
         *
         * <p>Arguments are read in {@code key, value, key, value...} order. If the array has
         * an odd length, the trailing key is ignored.
         *
         * @param placeholders alternating placeholder keys and values
         * @return this builder
         */
        @Contract("_ -> this")
        public @NotNull Builder placeholders(final @NotNull String @NotNull ... placeholders) {
            final int arrayLength = placeholders.length;
            for (int i = 0; i + 1 < arrayLength; i += 2) {
                this.placeholders.put(placeholders[i], placeholders[i + 1]);
            }

            return this;
        }

        /**
         * Adds alternating key/value placeholder pairs from a list.
         *
         * @param placeholders alternating placeholder keys and values
         * @return this builder
         */
        @Contract("_ -> this")
        public @NotNull Builder placeholders(final @NotNull List<String> placeholders) {
            return this.placeholders(placeholders.toArray(String[]::new));
        }

        /**
         * Adds all placeholder entries from the given map.
         *
         * @param placeholders the placeholder keys and values
         * @return this builder
         */
        @Contract("_ -> this")
        public @NotNull Builder placeholders(final @NotNull Map<String, String> placeholders) {
            this.placeholders.putAll(placeholders);
            return this;
        }

        /**
         * Adds or replaces a placeholder value.
         *
         * @param key the placeholder key (without braces)
         * @param value the value to substitute for the key
         * @return this builder
         */
        @Contract("_, _ -> this")
        public @NotNull Builder placeholder(final @NotNull String key, final @NotNull String value) {
            this.placeholders.put(key, value);
            return this;
        }

        /**
         * Adds or replaces a placeholder value using an integer.
         *
         * @param key the placeholder key (without braces)
         * @param value the integer value to substitute for the key
         * @return this builder
         */
        @Contract("_, _ -> this")
        public @NotNull Builder placeholder(final @NotNull String key, final int value) {
            this.placeholders.put(key, Integer.toString(value));
            return this;
        }

        /**
         * Builds an immutable {@link SignalContext} with the configured placeholders.
         *
         * @return a new signal context
         */
        public @NotNull SignalContext build() {
            return new SignalContext(this.placeholders);
        }
    }
}
