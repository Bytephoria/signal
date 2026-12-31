package team.bytephoria.signal.component;

import net.kyori.adventure.audience.Audience;
import org.jetbrains.annotations.NotNull;
import team.bytephoria.signal.SignalContext;
import team.bytephoria.signal.SignalType;
import team.bytephoria.signal.serializer.Serializer;

public final class ActionbarSignalMessage extends TextSignalMessage {

    private final String text;

    public ActionbarSignalMessage(
            final @NotNull Serializer serializer,
            final @NotNull String text
    ) {
        super(serializer);
        this.text = text;
    }

    @Override
    public @NotNull SignalType type() {
        return SignalType.ACTIONBAR;
    }

    @Override
    public void apply(final @NotNull Audience audience, final @NotNull SignalContext context) {
        audience.sendActionBar(super.render(this.text, context));
    }
}
