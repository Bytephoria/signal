package team.bytephoria.signal;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SignalContext {

    private final Map<String, String> placeholders;
    private SignalContext(final @NotNull Map<String, String> placeholders) {
        this.placeholders = placeholders;
    }

    public static @NotNull SignalContext empty() {
        return new SignalContext(Map.of());
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public @NotNull String resolve(final @NotNull String raw) {
        if (this.placeholders.isEmpty()) {
            return raw;
        }

        final char[] chars = raw.toCharArray();
        final StringBuilder output = new StringBuilder(chars.length);

        int i = 0;
        while (i < chars.length) {
            if (chars[i] != '{') {
                output.append(chars[i++]);
                continue;
            }

            final int start = ++i;
            while (i < chars.length && chars[i] != '}') {
                i++;
            }

            if (i >= chars.length) {
                output.append(chars, start - 1, chars.length - start + 1);
                break;
            }

            final String key = new String(chars, start, i - start);
            final String value = this.placeholders.get(key);

            if (value != null) {
                output.append(value);
            } else {
                output.append('{').append(key).append('}');
            }

            i++;
        }

        return output.toString();
    }

    public static final class Builder {

        private final Map<String, String> placeholders;

        private Builder() {
            this.placeholders = new HashMap<>();
        }

        @Contract("_ -> this")
        public Builder placeholders(final @NotNull String @NotNull ... placeholders) {
            final int arrayLength = placeholders.length;
            if (arrayLength == 0) {
                return this;
            }

            for (int i = 0; i < arrayLength; i += 2) {
                final int nextIndex = i + 1;
                if (nextIndex >= arrayLength) {
                    break;
                }

                final String key = placeholders[i];
                final String value = placeholders[nextIndex];
                this.placeholders.put(key, value);
            }

            return this;
        }

        @Contract("_ -> this")
        public Builder placeholders(final @NotNull List<String> placeholders) {
            return this.placeholders(placeholders.toArray(String[]::new));
        }

        @Contract("_ -> this")
        public Builder placeholders(final @NotNull Map<String, String> placeholders) {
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
            return new SignalContext(Map.copyOf(this.placeholders));
        }
    }
}
