package com.fateclient.module;

public class ComboModule extends TextModule {
    private final CombatTracker tracker;
    private final Setting timeout = add(Setting.number("Timeout (s)", 3, 1, 10, 0.5));

    public ComboModule(CombatTracker tracker) {
        super("Combo", true, 52, "Combo: ", "");
        this.tracker = tracker;
    }

    @Override
    protected String value() {
        tracker.comboTimeout = (long) (timeout.get() * 1000);
        return String.valueOf(tracker.getCombo());
    }
}
