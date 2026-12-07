package lu.uni.modelling.monopoly.gui.dialog;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;

import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.gui.view.Theme;
import lu.uni.modelling.monopoly.player.TokenType;

public final class SetupDialog {

    public record PlayerSetup(String name, TokenType token, boolean bot) {
    }

    private static final String TITLE = "New Monopoly game";

    private static final String[] DEFAULT_NAMES = {"Ivan", "Nolan", "Marwane", "Jeremy", "Player 5", "Player 6", "Player 7", "Player 8"};
    private static final int DEFAULT_PLAYER_COUNT = 4;
    private static final String NAME_HEADER = "Name";
    private static final String TOKEN_HEADER = "Token";
    private static final String BOT_HEADER = "Computer player";
    private static final String BOT_CHECKBOX = "bot";
    private static final String COUNT_LABEL = "Number of players:";
    private static final String ERROR_TITLE = "Check the players";
    private static final String SAME_NAME_ERROR = "Two players have the same name.";
    private static final String SAME_TOKEN_ERROR = "Two players have the same token.";
    private static final String EMPTY_NAME_ERROR = "Every player needs a name.";

    private SetupDialog() {
    }

    public static List<PlayerSetup> ask() {
        JSpinner count = new JSpinner(new SpinnerNumberModel(DEFAULT_PLAYER_COUNT, MonopolyGame.MIN_PLAYERS, MonopolyGame.MAX_PLAYERS, 1));
        List<JTextField> names = new ArrayList<>();
        List<JComboBox<TokenType>> tokens = new ArrayList<>();
        List<JCheckBox> bots = new ArrayList<>();
        JPanel rows = new JPanel(new GridLayout(0, 3, 8, 6));
        rows.add(bold(NAME_HEADER));
        rows.add(bold(TOKEN_HEADER));
        rows.add(bold(BOT_HEADER));

        for (int i = 0; i < MonopolyGame.MAX_PLAYERS; i++) {
            JTextField name = new JTextField(DEFAULT_NAMES[i], 12);
            JComboBox<TokenType> token = new JComboBox<>(TokenType.values());
            token.setSelectedIndex(i);
            JCheckBox bot = new JCheckBox(BOT_CHECKBOX, i > 0);
            names.add(name);
            tokens.add(token);
            bots.add(bot);
            rows.add(name);
            rows.add(token);
            rows.add(bot);
        }

        Runnable sync = () -> {
            int visible = (Integer) count.getValue();

            for (int i = 0; i < MonopolyGame.MAX_PLAYERS; i++) {
                names.get(i).setEnabled(i < visible);
                tokens.get(i).setEnabled(i < visible);
                bots.get(i).setEnabled(i < visible);
            }
        };
        count.addChangeListener(event -> sync.run());
        sync.run();

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.add(new JLabel(COUNT_LABEL), BorderLayout.WEST);
        top.add(count, BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBorder(new EmptyBorder(6, 6, 6, 6));
        panel.add(top, BorderLayout.NORTH);
        panel.add(rows, BorderLayout.CENTER);

        while (true) {
            int answer = JOptionPane.showConfirmDialog(null, panel, TITLE,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (answer != JOptionPane.OK_OPTION) {
                return List.of();
            }

            List<PlayerSetup> setups = new ArrayList<>();

            for (int i = 0; i < (Integer) count.getValue(); i++) {
                setups.add(new PlayerSetup(names.get(i).getText().trim(), (TokenType) tokens.get(i).getSelectedItem(),
                        bots.get(i).isSelected()));
            }

            String error = validate(setups);

            if (error == null) {
                return setups;
            }

            JOptionPane.showMessageDialog(null, error, ERROR_TITLE, JOptionPane.WARNING_MESSAGE);
        }
    }

    private static String validate(List<PlayerSetup> setups) {
        for (int i = 0; i < setups.size(); i++) {
            for (int j = i + 1; j < setups.size(); j++) {
                if (setups.get(i).name().equalsIgnoreCase(setups.get(j).name())) {
                    return SAME_NAME_ERROR;
                }

                if (setups.get(i).token() == setups.get(j).token()) {
                    return SAME_TOKEN_ERROR;
                }
            }

            if (setups.get(i).name().isBlank()) {
                return EMPTY_NAME_ERROR;
            }
        }

        return null;
    }

    private static JLabel bold(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.BODY_BOLD);

        return label;
    }
}
