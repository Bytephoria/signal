package team.bytephoria.signal.component;

import net.kyori.adventure.audience.Audience;
import org.jetbrains.annotations.NotNull;
import team.bytephoria.signal.SignalContext;
import team.bytephoria.signal.SignalType;
import team.bytephoria.signal.serializer.Serializer;

import java.util.List;

public final class MessageSignalMessage extends TextSignalMessage {

    private final List<String> lines;

    public MessageSignalMessage(
            final @NotNull Serializer serializer,
            final @NotNull List<String> lines
    ) {
        super(serializer);
        this.lines = List.copyOf(lines);
    }

    @Override
    public @NotNull SignalType type() {
        return SignalType.MESSAGE;
    }

    @Override
    public void apply(final @NotNull Audience audience, final @NotNull SignalContext context) {
        for (final String line : this.lines) {
            audience.sendMessage(super.render(line, context));
        }
    }
}
