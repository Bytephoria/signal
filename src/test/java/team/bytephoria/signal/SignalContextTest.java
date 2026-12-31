package team.bytephoria.signal;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class SignalContextTest {

    @Contract("_ -> new")
    private static @NotNull SignalContext context(final String... pairs) {
        return SignalContext.builder().placeholders(pairs).build();
    }

    @Nested
    class Basics {

        @Test
        void emptyContextReturnsSameInstance() {
            final String raw = "hello {name}";
            assertSame(raw, SignalContext.empty().resolve(raw));
        }

        @Test
        void builderWithoutPlaceholdersLeavesTextUntouched() {
            final String raw = "hello {name}";
            assertSame(raw, SignalContext.builder().build().resolve(raw));
        }

        @Test
        void emptyStringStaysEmpty() {
            assertEquals("", context("name", "Steve").resolve(""));
        }

        @ParameterizedTest
        @CsvSource({
                "'{name}',         'Steve'",
                "'{name} joined',  'Steve joined'",
                "'welcome {name}', 'welcome Steve'",
                "'a {name} b',     'a Steve b'"
        })
        void resolvesAtAnyPosition(final String raw, final String expected) {
            assertEquals(expected, context("name", "Steve").resolve(raw));
        }
    }

    @Nested
    class MultiplePlaceholders {

        @Test
        void resolvesDifferentKeys() {
            final SignalContext context = SignalContext.builder()
                    .placeholder("name", "Steve")
                    .placeholder("amount", 3)
                    .build();

            assertEquals("Steve x3", context.resolve("{name} x{amount}"));
        }

        @Test
        void resolvesRepeatedKey() {
            assertEquals("Steve, Steve and Steve",
                    context("name", "Steve").resolve("{name}, {name} and {name}"));
        }

        @Test
        void resolvesAdjacentPlaceholders() {
            assertEquals("1231", context("a", "1", "b", "2", "c", "3").resolve("{a}{b}{c}{a}"));
        }

        @Test
        void mixesKnownAndUnknown() {
            assertEquals("Steve {missing} admin {other}",
                    context("name", "Steve", "role", "admin")
                            .resolve("{name} {missing} {role} {other}"));
        }

        @Test
        void resolvesHundredsOfDistinctKeys() {
            final SignalContext.Builder builder = SignalContext.builder();
            final StringBuilder raw = new StringBuilder();
            final StringBuilder expected = new StringBuilder();

            for (int i = 0; i < 500; i++) {
                builder.placeholder("key" + i, i);
                raw.append("{key").append(i).append("};");
                expected.append(i).append(';');
            }

            assertEquals(expected.toString(), builder.build().resolve(raw.toString()));
        }
    }

    @Nested
    class Keys {

        // "Aa" y "BB" tienen el mismo hashCode, igual que "AaAa", "BBBB" y "AaBB"
        @Test
        void distinguishesKeysWithEqualHash() {
            final SignalContext context = context(
                    "Aa", "1", "BB", "2", "AaAa", "3", "BBBB", "4", "AaBB", "5");

            assertEquals("1 2 3 4 5", context.resolve("{Aa} {BB} {AaAa} {BBBB} {AaBB}"));
        }

        @Test
        void unknownKeyWithEqualHashIsNotReplaced() {
            assertEquals("{BB}", context("Aa", "1").resolve("{BB}"));
        }

        @ParameterizedTest
        @ValueSource(strings = {"{nam}", "{names}", "{Name}", "{NAME}", "{ name}", "{name }"})
        void matchingIsExact(final String raw) {
            assertEquals(raw, context("name", "Steve").resolve(raw));
        }

        @Test
        void supportsSpecialCharactersInKeys() {
            final SignalContext context = context("player.name", "a", "top-1", "b", "con espacio", "c", "año", "d");

            assertEquals("a b c d",
                    context.resolve("{player.name} {top-1} {con espacio} {año}"));
        }

        @Test
        void emptyKeyCanBeResolved() {
            assertEquals("empty", context("", "empty").resolve("{}"));
        }

        @Test
        void keyContainingBracesNeverMatches() {
            assertEquals("{a{b}", context("a{b", "x").resolve("{a{b}"));
        }
    }

    @Nested
    class Values {

        @Test
        void valuesAreNotResolvedAgain() {
            assertEquals("{b} 2", context("a", "{b}", "b", "2").resolve("{a} {b}"));
        }

        @Test
        void emptyValueRemovesPlaceholder() {
            assertEquals("hi !", context("name", "").resolve("hi {name}!"));
        }

        @Test
        void insertsRegexCharactersLiterally() {
            assertEquals("$1 \\n $0", context("v", "$1 \\n $0").resolve("{v}"));
        }

        @Test
        void supportsValueMuchLongerThanRaw() {
            final String value = "x".repeat(10_000);
            assertEquals(value + value, context("v", value).resolve("{v}{v}"));
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -15, Integer.MAX_VALUE, Integer.MIN_VALUE})
        void formatsIntegers(final int value) {
            final SignalContext context = SignalContext.builder()
                    .placeholder("v", value)
                    .build();

            assertEquals(Integer.toString(value), context.resolve("{v}"));
        }

        @Test
        void nullValueIsRejected() {
            final Map<String, String> map = new HashMap<>();
            map.put("name", null);
            final SignalContext.Builder builder = SignalContext.builder().placeholders(map);

            assertThrows(NullPointerException.class, builder::build);
        }
    }

    @Nested
    class Braces {

        @ParameterizedTest
        @ValueSource(strings = {
                "{", "}", "}{", "{{", "}}", "hi {name", "hi name}", "} name {",
                "{unknown}", "{} {asdasd} {asdd} asdasd { asdasd}", "{ asdas {asd}}}}}"
        })
        void leavesTextUntouched(final String raw) {
            assertSame(raw, context("name", "Steve").resolve(raw));
        }

        @ParameterizedTest
        @CsvSource({
                "'{{name}}',          '{Steve}'",
                "'{{{name}}}',        '{{Steve}}'",
                "'{ hello {name}',    '{ hello Steve'",
                "'{name}}',           'Steve}'",
                "'{{name}',           '{Steve'",
                "'}{name}{',          '}Steve{'",
                "'{name} {name',      'Steve {name'",
                "'{x {name} y}',      '{x Steve y}'"
        })
        void resolvesInnermostPair(final String raw, final String expected) {
            assertEquals(expected, context("name", "Steve").resolve(raw));
        }
    }

    @Nested
    class LongTexts {

        @Test
        void longTextWithoutBracesReturnsSameInstance() {
            final String raw = "lorem ipsum ".repeat(10_000);
            assertSame(raw, context("name", "Steve").resolve(raw));
        }

        @Test
        void resolvesThousandsOfPlaceholders() {
            final String raw = "Hello {name}, you have {coins} coins. ".repeat(5_000);
            final String expected = "Hello Steve, you have 100 coins. ".repeat(5_000);

            assertEquals(expected, context("name", "Steve", "coins", "100").resolve(raw));
        }

        @Test
        void resolvesPlaceholderAtTheEndOfLongText() {
            final String padding = "x".repeat(100_000);
            assertEquals(padding + "Steve", context("name", "Steve").resolve(padding + "{name}"));
        }

        @Test
        void handlesVeryLongKey() {
            final String key = "k".repeat(5_000);
            assertEquals("ok", context(key, "ok").resolve("{" + key + "}"));
        }

        @Test
        void handlesManyOpenBracesBeforeOnePlaceholder() {
            final String braces = "{".repeat(50_000);
            assertEquals(braces + "Steve", context("name", "Steve").resolve(braces + "{name}"));
        }

        @Test
        void preservesFormattingUnicodeAndLineBreaks() {
            final String raw = "<gradient:#ff0000:#00ff00>§a★ {name}</gradient>\n\t🎉 ¡Felicidades, {name}!";
            final String expected = "<gradient:#ff0000:#00ff00>§a★ Steve</gradient>\n\t🎉 ¡Felicidades, Steve!";

            assertEquals(expected, context("name", "Steve").resolve(raw));
        }
    }

    @Nested
    class BuilderBehavior {

        @Test
        void bulkVarargsPairs() {
            assertEquals("Steve/admin",
                    context("name", "Steve", "role", "admin").resolve("{name}/{role}"));
        }

        @Test
        void bulkVarargsIgnoresDanglingKey() {
            assertEquals("Steve/{dangling}",
                    context("name", "Steve", "dangling").resolve("{name}/{dangling}"));
        }

        @Test
        void emptyVarargsAddsNothing() {
            final String raw = "{name}";
            assertSame(raw, context().resolve(raw));
        }

        @Test
        void bulkListPairs() {
            final SignalContext context = SignalContext.builder()
                    .placeholders(List.of("name", "Steve", "role", "admin"))
                    .build();

            assertEquals("Steve/admin", context.resolve("{name}/{role}"));
        }

        @Test
        void singleVarargsValueAddsNothing() {
            final String raw = "{name}";
            assertSame(raw, context("name").resolve(raw));
        }

        @Test
        void bulkListIgnoresDanglingKey() {
            final SignalContext context = SignalContext.builder()
                    .placeholders(List.of("name", "Steve", "dangling"))
                    .build();

            assertEquals("Steve/{dangling}", context.resolve("{name}/{dangling}"));
        }

        @Test
        void bulkMap() {
            final SignalContext context = SignalContext.builder()
                    .placeholders(Map.of("name", "Steve"))
                    .build();

            assertEquals("Steve", context.resolve("{name}"));
        }

        @Test
        void lastValueWins() {
            final SignalContext context = SignalContext.builder()
                    .placeholder("name", "Steve")
                    .placeholders(Map.of("name", "Alex"))
                    .build();

            assertEquals("Alex", context.resolve("{name}"));
        }

        @Test
        void builtContextIsNotAffectedByBuilderChanges() {
            final SignalContext.Builder builder = SignalContext.builder().placeholder("name", "Steve");
            final SignalContext first = builder.build();
            final SignalContext second = builder.placeholder("name", "Alex").build();

            assertEquals("Steve", first.resolve("{name}"));
            assertEquals("Alex", second.resolve("{name}"));
        }

        @Test
        void builtContextIsNotAffectedBySourceMapChanges() {
            final Map<String, String> source = new HashMap<>(Map.of("name", "Steve"));
            final SignalContext context = SignalContext.builder().placeholders(source).build();
            source.put("name", "Alex");

            assertEquals("Steve", context.resolve("{name}"));
        }
    }

    @Test
    void matchesRegexReferenceOnRandomInput() {
        final Pattern pattern = Pattern.compile("\\{([^{}]*)}");
        final String[] keys = {"", "a", "b", "ab", "ba", "Aa", "BB"};
        final String alphabet = "{}{}abAB x";
        final Random random = new Random(42);

        for (int iteration = 0; iteration < 100_000; iteration++) {
            final Map<String, String> placeholders = new HashMap<>();
            for (final String key : keys) {
                if (random.nextBoolean()) {
                    placeholders.put(key, "<" + key + ">");
                }
            }

            final StringBuilder builder = new StringBuilder();
            for (int i = random.nextInt(24); i > 0; i--) {
                builder.append(alphabet.charAt(random.nextInt(alphabet.length())));
            }

            final String raw = builder.toString();
            final String expected = pattern.matcher(raw).replaceAll(match -> Matcher.quoteReplacement(
                    placeholders.getOrDefault(match.group(1), match.group())));

            final SignalContext context = SignalContext.builder().placeholders(placeholders).build();
            assertEquals(expected, context.resolve(raw), () -> "raw=" + raw + " map=" + placeholders);
        }
    }

    @Nested
    class Factories {

        @Test
        void ofSinglePair() {
            assertEquals("Steve", SignalContext.of("name", "Steve").resolve("{name}"));
        }

        @Test
        void ofVarargsPairs() {
            assertEquals("Steve/admin", SignalContext.of("name", "Steve", "role", "admin").resolve("{name}/{role}"));
        }

        @Test
        void ofMap() {
            assertEquals("Steve", SignalContext.of(Map.of("name", "Steve")).resolve("{name}"));
        }
    }
}