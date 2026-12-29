package com.fateclient.module;

/** Opcao de um modulo. TEXT usa a string; os outros tipos usam o numero. */
public class Setting {
    public enum Type { BOOL, NUMBER, COLOR, TEXT, KEY, CHOICE }

    public final String name;
    public final Type type;
    public final double min, max, step;
    public final String[] options;
    public boolean hidden;
    private final double defaultNumber;
    private final String defaultText;
    private double number;
    private String text;

    private Setting(String name, Type type, double number, String text, double min, double max, double step, String[] options) {
        this.name = name;
        this.type = type;
        this.number = this.defaultNumber = number;
        this.text = this.defaultText = text;
        this.min = min;
        this.max = max;
        this.step = step;
        this.options = options;
    }

    public static Setting toggle(String name, boolean value) {
        return new Setting(name, Type.BOOL, value ? 1 : 0, "", 0, 1, 1, null);
    }

    public static Setting number(String name, double value, double min, double max, double step) {
        return new Setting(name, Type.NUMBER, value, "", min, max, step, null);
    }

    public static Setting color(String name, int argb) {
        return new Setting(name, Type.COLOR, argb & 0xFFFFFFFFL, "", 0, 0xFFFFFFFFL, 1, null);
    }

    public static Setting text(String name, String value) {
        return new Setting(name, Type.TEXT, 0, value, 0, 0, 1, null);
    }

    public static Setting key(String name, int code) {
        return new Setting(name, Type.KEY, code, "", -100, 255, 1, null);
    }

    public static Setting choice(String name, int index, String... options) {
        return new Setting(name, Type.CHOICE, index, "", 0, options.length - 1, 1, options);
    }

    public double get() { return number; }
    public int asInt() { return (int) Math.round(number); }
    public boolean isOn() { return number >= 0.5; }
    public int argb() { return (int) (long) number; }
    public String str() { return text; }
    public String selected() { return options[asInt()]; }

    public void set(double value) {
        if (type == Type.NUMBER) value = Math.round(value / step) * step;
        number = Math.max(min, Math.min(max, value));
    }

    public void setText(String value) { text = value; }

    public void reset() {
        number = defaultNumber;
        text = defaultText;
    }
}
