package lu.uni.modelling.monopoly.gui.view;

import java.awt.Color;
import java.awt.Font;
import java.util.Map;

import lu.uni.modelling.monopoly.board.ColorType;

public final class Theme {

    public static final Color TABLE = new Color(0x18231E);
    public static final Color BOARD = new Color(0xF5F1E6);
    public static final Color BOARD_CENTER = new Color(0xEFE9D8);
    public static final Color CELL = new Color(0xFBF8F0);
    public static final Color CORNER = new Color(0xE6DFC9);
    public static final Color HIGHLIGHT = new Color(0xFFF4E5);
    public static final Color GRID_LINE = new Color(0xC9C2AE);
    public static final Color INK = new Color(0x1B1F1D);
    public static final Color MUTED = new Color(0x5B635F);
    public static final Color OUTLINE = new Color(0x0E1512);
    public static final Color CARD = Color.WHITE;
    public static final Color PRIMARY = new Color(0x1D4ED8);
    public static final Color DISABLED_BG = new Color(0xE4E7E5);
    public static final Color DISABLED_FG = new Color(0x6B726E);
    public static final Color MONEY = new Color(0x166534);
    public static final Color LOG_BG = new Color(0x0E1512);
    public static final Color LOG_FG = new Color(0xD6DDD9);
    public static final Color TITLE_RED = new Color(0xB42318);
    public static final Color HOUSE = new Color(0x2F9E44);
    public static final Color HOTEL = new Color(0xC92A2A);
    public static final Color PROMPT_BG = new Color(0xFFF4E5);
    public static final Color PROMPT_BORDER = new Color(0xF7C98B);

    private static final Color[] PLAYER_COLORS = {
        new Color(0xC2410C), new Color(0x1D4ED8), new Color(0x7E22CE), new Color(0x0F766E),
        new Color(0xB45309), new Color(0xBE185D), new Color(0x4D7C0F), new Color(0x334155)
    };

    public static final Map<ColorType, Color> GROUP_COLORS = Map.of(
            ColorType.BROWN, new Color(0x955436),
            ColorType.LIGHT_BLUE, new Color(0xAAE0FA),
            ColorType.PINK, new Color(0xD93A96),
            ColorType.ORANGE, new Color(0xF7941D),
            ColorType.RED, new Color(0xED1B24),
            ColorType.YELLOW, new Color(0xFEF200),
            ColorType.GREEN, new Color(0x1FB25A),
            ColorType.DARK_BLUE, new Color(0x0072BB));

    public static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font BODY_BOLD = new Font(Font.SANS_SERIF, Font.BOLD, 13);
    public static final Font LABEL = new Font(Font.SANS_SERIF, Font.BOLD, 11);
    public static final Font HEADLINE = new Font(Font.SANS_SERIF, Font.BOLD, 22);
    public static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 12);

    private Theme() {
    }

    public static Color playerColor(int index) {
        return PLAYER_COLORS[index % PLAYER_COLORS.length];
    }
}
