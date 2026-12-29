package com.fateclient.module;

import java.util.Locale;

public class ReachModule extends TextModule {
    private final CombatTracker tracker;
    private final Setting decimals = add(Setting.number("Casas decimais", 2, 0, 3, 1));

    public ReachModule(CombatTracker tracker) {
        super("Reach", true, 68, "", " blocks");
        this.tracker = tracker;
    }

    @Override
    protected String value() {
        double reach = tracker.getReach();
        return reach == 0 ? "--" : String.format(Locale.US, "%." + decimals.asInt() + "f", reach);
    }
}
