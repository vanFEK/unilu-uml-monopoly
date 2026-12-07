package lu.uni.modelling.monopoly.gui.dialog;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;

import lu.uni.modelling.monopoly.board.square.OwnableSquare;
import lu.uni.modelling.monopoly.board.square.StreetProperty;
import lu.uni.modelling.monopoly.gui.view.Theme;
import lu.uni.modelling.monopoly.player.Player;

public class ManageDialog extends JDialog {

    private static final String TITLE_PREFIX = "Manage properties - ";
    private static final String CLOSE_LABEL = "Close";

    private static final String BUILD_LABEL = "Build";
    private static final String SELL_LABEL = "Sell building";
    private static final String MORTGAGE_LABEL = "Mortgage";
    private static final String UNMORTGAGE_LABEL = "Unmortgage";
    private static final String BUILD_FAILURE = "Needs the full colour group, even building, money and bank stock.";
    private static final String SELL_FAILURE = "Sell evenly, starting with the most built street.";
    private static final String MORTGAGE_FAILURE = "Sell the buildings of this colour group first.";
    private static final String UNMORTGAGE_FAILURE = "Not mortgaged, or not enough money.";
    private static final String HEADER = "<html><b>%s</b> has $%d. Select a property, then an action.</html>";
    private static final String GROUP_TEXT = "  [%s]";
    private static final String HOTEL_TEXT = "  hotel";
    private static final String HOUSES_TEXT = "  %d house(s)";
    private static final String HOUSE_COST_TEXT = "  · house cost $%d";
    private static final String MORTGAGED_TEXT = "  · MORTGAGED (unmortgage $%d)";
    private static final String MORTGAGE_VALUE_TEXT = "  · mortgage value $%d";
    private static final int WIDTH = 640;
    private static final int HEIGHT = 460;

    private final Player player;
    private final DefaultListModel<OwnableSquare> model = new DefaultListModel<>();
    private final JList<OwnableSquare> list = new JList<>(this.model);
    private final JLabel status = new JLabel(" ");

    public ManageDialog(JFrame owner, Player player) {
        super(owner, TITLE_PREFIX + player.getName(), true);
        this.player = player;
        this.setLayout(new BorderLayout(10, 10));
        ((JPanel) this.getContentPane()).setBorder(new EmptyBorder(14, 14, 14, 14));

        this.list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.list.setFont(Theme.BODY);
        this.list.setCellRenderer((jList, property, index, selected, focused) -> {
            JLabel label = new JLabel(describe(property));
            label.setOpaque(true);
            label.setFont(Theme.BODY);
            label.setBorder(new EmptyBorder(6, 8, 6, 8));
            label.setBackground(selected ? Theme.HIGHLIGHT : java.awt.Color.WHITE);
            label.setForeground(Theme.INK);

            return label;
        });

        JPanel buttons = new JPanel(new GridLayout(1, 5, 8, 0));
        buttons.add(this.button(BUILD_LABEL, () -> this.street() != null && this.player.buildUpgrade(this.street()),
                BUILD_FAILURE));
        buttons.add(this.button(SELL_LABEL, () -> this.street() != null && this.player.sellUpgrade(this.street()),
                SELL_FAILURE));
        buttons.add(this.button(MORTGAGE_LABEL, () -> this.selected() != null && this.player.mortgage(this.selected()),
                MORTGAGE_FAILURE));
        buttons.add(this.button(UNMORTGAGE_LABEL, () -> this.selected() != null && this.player.unmortgage(this.selected()),
                UNMORTGAGE_FAILURE));
        JButton close = new JButton(CLOSE_LABEL);
        close.addActionListener(event -> this.dispose());
        buttons.add(close);

        JLabel header = new JLabel(String.format(HEADER, player.getName(), player.getMoney()));
        header.setFont(Theme.BODY);
        this.status.setFont(Theme.BODY);
        this.status.setForeground(Theme.HOTEL);

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.add(buttons, BorderLayout.CENTER);
        south.add(this.status, BorderLayout.SOUTH);

        this.add(header, BorderLayout.NORTH);
        this.add(new JScrollPane(this.list), BorderLayout.CENTER);
        this.add(south, BorderLayout.SOUTH);
        this.reload();
        this.setSize(WIDTH, HEIGHT);
        this.setLocationRelativeTo(owner);
    }

    private JButton button(String label, java.util.function.BooleanSupplier action, String failure) {
        JButton button = new JButton(label);
        button.addActionListener(event -> {
            int index = this.list.getSelectedIndex();
            boolean done = action.getAsBoolean();
            this.status.setText(done ? " " : failure);
            this.reload();
            this.list.setSelectedIndex(Math.min(Math.max(index, 0), this.model.size() - 1));
        });

        return button;
    }

    private void reload() {
        this.model.clear();
        this.player.getProperties().forEach(this.model::addElement);
    }

    private OwnableSquare selected() {
        return this.list.getSelectedValue();
    }

    private StreetProperty street() {
        if (this.selected() instanceof StreetProperty street) {
            return street;
        }

        return null;
    }

    private static String describe(OwnableSquare property) {
        StringBuilder text = new StringBuilder(property.getName());

        if (property instanceof StreetProperty street) {
            text.append(String.format(GROUP_TEXT, street.getColorGroup().getColor()));

            if (street.hasHotel()) {
                text.append(HOTEL_TEXT);
            } else if (street.getHouseCount() > 0) {
                text.append(String.format(HOUSES_TEXT, street.getHouseCount()));
            }

            text.append(String.format(HOUSE_COST_TEXT, street.getHouseCost()));
        }

        if (property.isMortgaged()) {
            text.append(String.format(MORTGAGED_TEXT, property.getUnmortgageCost()));
        } else {
            text.append(String.format(MORTGAGE_VALUE_TEXT, property.getMortgageValue()));
        }

        return text.toString();
    }
}
