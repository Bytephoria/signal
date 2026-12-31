package team.bytephoria.signal.configurate;

import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.Test;
import org.spongepowered.configurate.BasicConfigurationNode;
import org.spongepowered.configurate.ConfigurationNode;
import team.bytephoria.signal.SignalDefinition;
import team.bytephoria.signal.SignalType;
import team.bytephoria.signal.component.MessageSignalMessage;
import team.bytephoria.signal.component.SoundSignalComponent;
import team.bytephoria.signal.component.TitleSignalMessage;
import team.bytephoria.signal.serializer.Serializer;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigurateSignalSourceTest {

    private static final Serializer PLAIN = Component::text;

    @Test
    void loadsNestedDefinitionsByPath() throws Exception {
        final ConfigurationNode root = BasicConfigurationNode.root();
        root.node("companion", "summon-success", "message").set("<green>ok");
        root.node("companion", "summon-fail", "action-bar").set("nope");

        final Map<String, SignalDefinition> definitions = new ConfigurateSignalSource(root, PLAIN).load();

        assertEquals(2, definitions.size());
        assertTrue(definitions.get("companion.summon-success").has(SignalType.MESSAGE));
        assertTrue(definitions.get("companion.summon-fail").has(SignalType.ACTIONBAR));
    }

    @Test
    void parsesStringAndListMessages() throws Exception {
        final ConfigurationNode root = BasicConfigurationNode.root();
        root.node("single", "message").set("hello {name}");
        root.node("multi", "message").setList(String.class, List.of("line 1", "line 2"));

        final Map<String, SignalDefinition> definitions = new ConfigurateSignalSource(root, PLAIN).load();

        final MessageSignalMessage single = assertInstanceOf(
                MessageSignalMessage.class,
                definitions.get("single").component(SignalType.MESSAGE).orElseThrow());
        final MessageSignalMessage multi = assertInstanceOf(
                MessageSignalMessage.class,
                definitions.get("multi").component(SignalType.MESSAGE).orElseThrow());

        assertEquals(SignalType.MESSAGE, single.type());
        assertEquals(SignalType.MESSAGE, multi.type());
    }

    @Test
    void parsesActionbar() throws Exception {
        final ConfigurationNode root = BasicConfigurationNode.root();
        root.node("demo", "action-bar").set("ready");

        final SignalDefinition definition = new ConfigurateSignalSource(root, PLAIN).load().get("demo");

        assertTrue(definition.has(SignalType.ACTIONBAR));
    }

    @Test
    void parsesTitleWithDefaults() throws Exception {
        final ConfigurationNode root = BasicConfigurationNode.root();
        root.node("demo", "title", "title").set("Hello");
        root.node("demo", "title", "subtitle").set("World");

        final SignalDefinition definition = new ConfigurateSignalSource(root, PLAIN).load().get("demo");
        final TitleSignalMessage title = assertInstanceOf(
                TitleSignalMessage.class,
                definition.component(SignalType.TITLE).orElseThrow());

        assertEquals(SignalType.TITLE, title.type());
    }

    @Test
    void parsesSoundFromStringAndMap() throws Exception {
        final ConfigurationNode root = BasicConfigurationNode.root();
        root.node("simple", "sound").set("entity.player.levelup");
        root.node("mapped", "sound", "key").set("entity.player.levelup");
        root.node("mapped", "sound", "volume").set(0.5f);
        root.node("mapped", "sound", "pitch").set(1.2f);

        final Map<String, SignalDefinition> definitions = new ConfigurateSignalSource(root, PLAIN).load();

        assertInstanceOf(SoundSignalComponent.class, definitions.get("simple").component(SignalType.SOUND).orElseThrow());
        assertInstanceOf(SoundSignalComponent.class, definitions.get("mapped").component(SignalType.SOUND).orElseThrow());
    }

    @Test
    void soundWithoutKeyFails() throws Exception {
        final ConfigurationNode root = BasicConfigurationNode.root();
        root.node("broken", "sound", "volume").set(1.0f);

        assertThrows(IllegalStateException.class, () -> new ConfigurateSignalSource(root, PLAIN).load());
    }

    @Test
    void effectWithoutTypeFails() throws Exception {
        final ConfigurationNode root = BasicConfigurationNode.root();
        root.node("broken", "effect", "duration").set(20);

        assertThrows(IllegalStateException.class, () -> new ConfigurateSignalSource(root, PLAIN).load());
    }
}
