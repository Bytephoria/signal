package team.bytephoria.signal.component;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.sound.Sound;
import org.jetbrains.annotations.NotNull;
import team.bytephoria.signal.SignalComponent;
import team.bytephoria.signal.SignalContext;
import team.bytephoria.signal.SignalType;

import java.util.Objects;

public final class SoundSignalComponent implements SignalComponent {

    private final Sound sound;

    public SoundSignalComponent(final @NotNull Sound sound) {
        this.sound = Objects.requireNonNull(sound, "sound");
    }

    @Override
    public @NotNull SignalType type() {
        return SignalType.SOUND;
    }

    @Override
    public void apply(final @NotNull Audience audience, final @NotNull SignalContext context) {
        audience.playSound(this.sound);
    }
}
