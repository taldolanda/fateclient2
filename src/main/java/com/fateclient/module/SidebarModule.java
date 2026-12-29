package com.fateclient.module;

import com.fateclient.gui.Fonts;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;

import java.util.ArrayList;
import java.util.List;

/** Substitui a scoreboard lateral (chamado pelo MixinGuiIngame). */
public class SidebarModule extends HudModule {
    private static SidebarModule instance;
    private final Setting hide = add(Setting.toggle("Ocultar sidebar", false));
    private final Setting numbers = add(Setting.toggle("Mostrar numeros", false));
    private final Setting titleBackground = add(Setting.color("Fundo do titulo", 0x99000000));
    private final Setting showTitle = add(Setting.toggle("Mostrar titulo (topo)", true));
    private final Setting titleColor = add(Setting.color("Cor do titulo", 0xFFFFFFFF));
    private final Setting ownTitleColor = add(Setting.toggle("Usar minha cor no titulo", false));
    private final Setting titleText = add(Setting.text("Texto do titulo (vazio = servidor)", ""));
    private final Setting align = add(Setting.choice("Alinhar titulo", 1, "Esquerda", "Centro", "Direita"));
    private final Setting numberColor = add(Setting.color("Cor dos numeros", 0xFFFF5555));
    private final List<String> names = new ArrayList<String>();
    private final List<String> points = new ArrayList<String>();
    private String title = "";
    private int width;

    public SidebarModule() {
        super("Sidebar", true, -1, -1);
        external = true;
        instance = this;
        sample();
    }

    public static boolean handle(ScoreObjective objective) {
        SidebarModule m = instance;
        if (m == null || !m.isEnabled()) return false;
        if (!m.hide.isOn()) {
            m.read(objective);
            m.render();
        }
        return true;
    }

    private void sample() {
        title = "Sidebar";
        names.clear();
        points.clear();
        for (int i = 3; i > 0; i--) {
            names.add("Linha de exemplo");
            points.add(String.valueOf(i));
        }
        measure();
    }

    private void read(ScoreObjective objective) {
        Scoreboard board = objective.getScoreboard();
        List<Score> scores = new ArrayList<Score>();
        for (Score score : board.getSortedScores(objective)) {
            if (score.getPlayerName() != null && !score.getPlayerName().startsWith("#")) scores.add(score);
        }
        title = objective.getDisplayName();
        names.clear();
        points.clear();
        // A lista vem em ordem crescente; o maior fica em cima
        for (int i = scores.size() - 1; i >= Math.max(0, scores.size() - 15); i--) {
            Score score = scores.get(i);
            ScorePlayerTeam team = board.getPlayersTeam(score.getPlayerName());
            names.add(ScorePlayerTeam.formatPlayerName(team, score.getPlayerName()));
            points.add(String.valueOf(score.getScorePoints()));
        }
        measure();
    }

    private void measure() {
        width = mc.fontRendererObj == null ? 80 : showTitle.isOn() ? Fonts.width(heading()) : 0;
        if (mc.fontRendererObj == null) return;
        for (int i = 0; i < names.size(); i++) {
            String line = numbers.isOn() ? names.get(i) + "  " + points.get(i) : names.get(i);
            width = Math.max(width, Fonts.width(line));
        }
    }

    private String heading() {
        String s = titleText.str().isEmpty() ? title : titleText.str();
        return ownTitleColor.isOn() ? s.replaceAll("\u00a7.", "") : s;
    }

    private int titleHeight() { return showTitle.isOn() ? 11 : 0; }

    @Override
    public void changed(Setting setting) { measure(); }

    @Override
    protected int autoX(ScaledResolution res) { return res.getScaledWidth() - width() - 2; }

    @Override
    protected int autoY(ScaledResolution res) { return (res.getScaledHeight() - height()) / 2; }

    @Override
    protected int contentWidth() { return width + 6; }

    @Override
    protected int contentHeight() { return titleHeight() + names.size() * 9 + 2; }

    @Override
    protected void drawContent() {
        int w = contentWidth();
        if (showTitle.isOn()) {
            String head = heading();
            int space = w - 6 - Fonts.width(head);
            box(0, 0, w, 11, titleBackground.argb());
            text(head, 3 + space * align.asInt() / 2, 2, ownTitleColor.isOn() ? titleColor.argb() : textColor.argb());
        }
        for (int i = 0; i < names.size(); i++) {
            int y = titleHeight() + 1 + i * 9;
            text(names.get(i), 3, y, textColor.argb());
            if (numbers.isOn()) {
                String p = points.get(i);
                text(p, w - 3 - Fonts.width(p), y, numberColor.argb());
            }
        }
    }
}
