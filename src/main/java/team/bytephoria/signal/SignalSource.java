package team.bytephoria.signal;

import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * Source of signal definitions.
 *
 * <p>Implementations load definitions from a backing store (configuration files, database,
 * code, etc.) and return them keyed by their dot-notation path. The core module does not
 * depend on any specific source format.
 */
public interface SignalSource {

    /**
     * Loads all available signal definitions.
     *
     * @return a map of signal path to definition
     */
    @NotNull Map<String, SignalDefinition> load();

}
