package team.bytephoria.signal;

import team.bytephoria.signal.component.ActionbarSignalMessage;
import team.bytephoria.signal.component.EffectSignalComponent;
import team.bytephoria.signal.component.MessageSignalMessage;
import team.bytephoria.signal.component.SoundSignalComponent;
import team.bytephoria.signal.component.TitleSignalMessage;

/**
 * Supported signal delivery channels.
 *
 * <p>Each type is associated with the component implementation that represents it.
 */
public enum SignalType {

    MESSAGE(MessageSignalMessage.class),
    ACTIONBAR(ActionbarSignalMessage.class),
    TITLE(TitleSignalMessage.class),
    SOUND(SoundSignalComponent.class),
    EFFECT(EffectSignalComponent.class);

    private final Class<? extends SignalComponent> componentClass;
    SignalType(final Class<? extends SignalComponent> componentClass) {
        this.componentClass = componentClass;
    }

    /**
     * Returns the component class associated with this signal type.
     *
     * @return the expected component implementation class
     */
    public Class<? extends SignalComponent> componentClass() {
        return this.componentClass;
    }
}
