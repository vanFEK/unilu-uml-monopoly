package lu.uni.modelling.monopoly.gui.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.text.DefaultCaret;

import lu.uni.modelling.monopoly.gui.UserAction;
import lu.uni.modelling.monopoly.gui.view.GameSnapshot.PlayerView;

public class SidePanel extends JPanel {

    public static final String END_TURN_LABEL = "End turn";
    public static final String ROLL_AGAIN_LABEL = "Roll again";
    public static final String PLAYING_PROMPT = "Playing...";

    private static final int WIDTH = 430;
    private static final String WAITING_TEXT = "Waiting for players";
    private static final String START_PROMPT = "The game is about to start.";
    private static final String CURRENT_TURN_CAPTION = "CURRENT TURN";
    private static final String PLAYERS_CAPTION = "PLAYERS";
    private static final String LOG_CAPTION = "GAME LOG";
    private static final String BUY_LABEL = "Buy";
    private static final String AUCTION_LABEL = "Auction it";
    private static final String ROLL_LABEL = "Roll dice";
    private static final String MANAGE_LABEL = "Manage properties";
    private static final String TRADE_LABEL = "Propose trade";
    private static final String BANKRUPT_TEXT = "Bankrupt";
    private static final String IN_JAIL_BADGE = " IN JAIL ";
    private static final String JAIL_CARD_TEXT = " · jail card";
    private static final String PROPERTY_SINGULAR = " property";
    private static final String PROPERTY_PLURAL = " properties";
    private static final String SEPARATOR = " · ";
    private static final String MONEY_FORMAT = "$%,d";
    private static final String NO_MONEY = "-";

    private final Avatar avatar = new Avatar(36);
    private final JLabel turnName = new JLabel(WAITING_TEXT);
    private final JLabel turnMoney = new JLabel("");
    private final JTextArea prompt = new JTextArea(2, 20);
    private final Map<UserAction, ActionButton> buttons = new EnumMap<>(UserAction.class);
    private final JPanel playerRows = new JPanel();
    private final JTextArea log = new JTextArea();
    private Consumer<UserAction> actionHandler = action -> { };

    public SidePanel() {
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.setBackground(Theme.TABLE);
        this.setBorder(new EmptyBorder(20, 0, 20, 20));
        this.setPreferredSize(new Dimension(WIDTH, 900));

        this.add(this.turnCard());
        this.add(Box.createVerticalStrut(14));
        this.add(this.playersCard());
        this.add(Box.createVerticalStrut(14));
        this.add(this.logCard());
    }

    public void setActionHandler(Consumer<UserAction> actionHandler) {
        this.actionHandler = actionHandler;
    }

    public void update(GameSnapshot snapshot) {
        if (snapshot.currentPlayer() >= 0) {
            PlayerView current = snapshot.players().get(snapshot.currentPlayer());
            this.avatar.set(current.name(), Theme.playerColor(current.color()));
            this.turnName.setText(current.name() + SEPARATOR + current.token());
            this.turnMoney.setText(String.format(MONEY_FORMAT, current.money()));
        }

        this.playerRows.removeAll();

        for (PlayerView player : snapshot.players()) {
            this.playerRows.add(this.playerRow(player));
        }

        this.playerRows.revalidate();
        this.playerRows.repaint();
    }

    public void setPrompt(String text) {
        this.prompt.setText(text.replace("<br>", "\n").replaceAll("<[^>]+>", ""));
    }

    public void setAvailable(Set<UserAction> actions, UserAction primary, String endLabel) {
        for (Map.Entry<UserAction, ActionButton> entry : this.buttons.entrySet()) {
            entry.getValue().setEnabled(actions.contains(entry.getKey()));
            entry.getValue().setPrimary(entry.getKey() == primary);
        }

        this.buttons.get(UserAction.END_TURN).setText(endLabel);
    }

    public void appendLog(String line) {
        if (line.isEmpty()) {
            return;
        }

        this.log.append(line + "\n");
    }

    private JComponent turnCard() {
        JPanel card = card();
        card.setLayout(new BorderLayout(0, 14));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        names.add(caption(CURRENT_TURN_CAPTION));
        this.turnName.setFont(Theme.HEADLINE.deriveFont(20f));
        this.turnName.setForeground(Theme.INK);
        names.add(this.turnName);
        this.turnMoney.setFont(Theme.HEADLINE);
        this.turnMoney.setForeground(Theme.MONEY);
        header.add(this.avatar, BorderLayout.WEST);
        header.add(names, BorderLayout.CENTER);
        header.add(this.turnMoney, BorderLayout.EAST);

        JPanel promptBox = new JPanel(new BorderLayout());
        promptBox.setBackground(Theme.PROMPT_BG);
        promptBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.PROMPT_BORDER),
                new EmptyBorder(10, 12, 10, 12)));
        this.prompt.setFont(Theme.BODY.deriveFont(14f));
        this.prompt.setForeground(Theme.INK);
        this.prompt.setEditable(false);
        this.prompt.setFocusable(false);
        this.prompt.setOpaque(false);
        this.prompt.setLineWrap(true);
        this.prompt.setWrapStyleWord(true);
        this.prompt.setBorder(null);
        this.setPrompt(START_PROMPT);
        promptBox.add(this.prompt);

        JPanel grid = new JPanel(new GridLayout(3, 2, 10, 10));
        grid.setOpaque(false);
        this.addButton(grid, UserAction.BUY, BUY_LABEL);
        this.addButton(grid, UserAction.AUCTION, AUCTION_LABEL);
        this.addButton(grid, UserAction.ROLL, ROLL_LABEL);
        this.addButton(grid, UserAction.MANAGE, MANAGE_LABEL);
        this.addButton(grid, UserAction.TRADE, TRADE_LABEL);
        this.addButton(grid, UserAction.END_TURN, END_TURN_LABEL);

        card.add(header, BorderLayout.NORTH);
        card.add(promptBox, BorderLayout.CENTER);
        card.add(grid, BorderLayout.SOUTH);

        return card;
    }

    private void addButton(JPanel grid, UserAction action, String label) {
        ActionButton button = new ActionButton(label);
        button.setEnabled(false);
        button.addActionListener(event -> this.actionHandler.accept(action));
        this.buttons.put(action, button);
        grid.add(button);
    }

    private JComponent playersCard() {
        JPanel card = card();
        card.setLayout(new BorderLayout(0, 6));
        card.add(caption(PLAYERS_CAPTION), BorderLayout.NORTH);
        this.playerRows.setOpaque(false);
        this.playerRows.setLayout(new BoxLayout(this.playerRows, BoxLayout.Y_AXIS));
        card.add(this.playerRows, BorderLayout.CENTER);

        return card;
    }

    private JComponent playerRow(PlayerView player) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xEEF0EE)),
                new EmptyBorder(7, 0, 7, 0)));
        row.setMaximumSize(new Dimension(WIDTH, 52));

        Avatar dot = new Avatar(26);
        dot.set(player.name(), player.bankrupt() ? Theme.DISABLED_FG : Theme.playerColor(player.color()));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(player.name());
        name.setFont(Theme.BODY_BOLD.deriveFont(14f));
        name.setForeground(player.bankrupt() ? Theme.DISABLED_FG : Theme.INK);
        String detail = player.bankrupt()
                ? BANKRUPT_TEXT
                : player.token() + SEPARATOR + player.squareName() + SEPARATOR + player.properties()
                        + (player.properties() == 1 ? PROPERTY_SINGULAR : PROPERTY_PLURAL)
                        + (player.jailCards() > 0 ? JAIL_CARD_TEXT : "");
        JLabel info = new JLabel(detail);
        info.setFont(Theme.BODY.deriveFont(12f));
        info.setForeground(Theme.MUTED);
        text.add(name);
        text.add(info);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        right.setOpaque(false);

        if (player.inJail()) {
            JLabel badge = new JLabel(IN_JAIL_BADGE);
            badge.setOpaque(true);
            badge.setBackground(new Color(0xFDE7D8));
            badge.setForeground(new Color(0x7A2E0E));
            badge.setFont(Theme.LABEL);
            right.add(badge);
        }

        JLabel money = new JLabel(player.bankrupt() ? NO_MONEY : String.format(MONEY_FORMAT, player.money()));
        money.setFont(Theme.BODY_BOLD.deriveFont(15f));
        money.setForeground(Theme.INK);
        right.add(money);

        row.add(dot, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);

        return row;
    }

    private JComponent logCard() {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Theme.LOG_BG);
        card.setBorder(new EmptyBorder(14, 16, 14, 16));
        JLabel title = caption(LOG_CAPTION);
        title.setForeground(new Color(0x9AA59F));
        card.add(title, BorderLayout.NORTH);

        this.log.setEditable(false);
        this.log.setLineWrap(true);
        this.log.setWrapStyleWord(true);
        this.log.setFont(Theme.MONO);
        this.log.setBackground(Theme.LOG_BG);
        this.log.setForeground(Theme.LOG_FG);
        ((DefaultCaret) this.log.getCaret()).setUpdatePolicy(DefaultCaret.ALWAYS_UPDATE);

        JScrollPane scroll = new JScrollPane(this.log);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.LOG_BG);
        scroll.setPreferredSize(new Dimension(WIDTH, 220));
        card.add(scroll, BorderLayout.CENTER);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        return card;
    }

    private static JPanel card() {
        JPanel card = new JPanel();
        card.setBackground(Theme.CARD);
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        return card;
    }

    private static JLabel caption(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.LABEL);
        label.setForeground(Theme.MUTED);

        return label;
    }

    static final class Avatar extends JComponent {

        private final int diameter;
        private String initial = "?";
        private Color color = Theme.DISABLED_FG;

        Avatar(int diameter) {
            this.diameter = diameter;
            this.setPreferredSize(new Dimension(diameter, diameter));
        }

        void set(String name, Color color) {
            this.initial = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
            this.color = color;
            this.repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int y = (this.getHeight() - this.diameter) / 2;
            g.setColor(this.color);
            g.fillOval(0, y, this.diameter, this.diameter);
            g.setColor(Color.WHITE);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, this.diameter / 2));
            FontMetrics metrics = g.getFontMetrics();
            g.drawString(this.initial, (this.diameter - metrics.stringWidth(this.initial)) / 2,
                    y + (this.diameter + metrics.getAscent() - metrics.getDescent()) / 2);
            g.dispose();
        }
    }

    static final class ActionButton extends JButton {

        private boolean primary;

        ActionButton(String label) {
            super(label);
            this.setFont(Theme.BODY_BOLD.deriveFont(14f));
            this.setFocusPainted(false);
            this.setContentAreaFilled(false);
            this.setBorderPainted(false);
            this.setOpaque(false);
            this.setPreferredSize(new Dimension(180, 46));
        }

        void setPrimary(boolean primary) {
            this.primary = primary;
            this.repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color background = Color.WHITE;
            Color border = new Color(0xC9CFCB);
            Color text = Theme.INK;

            if (!this.isEnabled()) {
                background = Theme.DISABLED_BG;
                border = Theme.DISABLED_BG;
                text = Theme.DISABLED_FG;
            } else if (this.primary) {
                background = this.getModel().isPressed() ? Theme.PRIMARY.darker() : Theme.PRIMARY;
                border = background;
                text = Color.WHITE;
            } else if (this.getModel().isRollover()) {
                background = new Color(0xF1F4F2);
            }

            g.setColor(background);
            g.fillRoundRect(0, 0, this.getWidth() - 1, this.getHeight() - 1, 12, 12);
            g.setColor(border);
            g.drawRoundRect(0, 0, this.getWidth() - 1, this.getHeight() - 1, 12, 12);
            g.setColor(text);
            g.setFont(this.getFont());
            FontMetrics metrics = g.getFontMetrics();
            g.drawString(this.getText(), (this.getWidth() - metrics.stringWidth(this.getText())) / 2,
                    (this.getHeight() + metrics.getAscent() - metrics.getDescent()) / 2);
            g.dispose();
        }
    }
}
