package lu.uni.modelling.monopoly.gui.dialog;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;

import lu.uni.modelling.monopoly.board.square.OwnableSquare;
import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.game.Trade;
import lu.uni.modelling.monopoly.gui.view.Theme;
import lu.uni.modelling.monopoly.player.Player;

public final class TradeDialog {

    private static final String TITLE = "Propose a trade";
    private static final String OFFER_TITLE = "You offer (Ctrl+click for several)";
    private static final String REQUEST_TITLE = "You ask for";
    private static final String OFFER_MONEY_LABEL = "Money you offer:";
    private static final String REQUEST_MONEY_LABEL = "Money you ask for:";
    private static final String RECEIVER_TITLE = "Trade with";
    private static final int MONEY_STEP = 10;
    private static final int MAX_REQUESTED_MONEY = 100_000;

    private TradeDialog() {
    }

    public static Trade compose(JFrame owner, Player proposer, MonopolyGame game) {
        List<Player> others = game.getActivePlayers().stream().filter(player -> player != proposer).toList();

        if (others.isEmpty()) {
            return null;
        }

        JComboBox<Player> receiver = new JComboBox<>(others.toArray(new Player[0]));
        JList<OwnableSquare> offered = new JList<>(proposer.getProperties().toArray(new OwnableSquare[0]));
        DefaultListModel<OwnableSquare> requestedModel = new DefaultListModel<>();
        JList<OwnableSquare> requested = new JList<>(requestedModel);
        JSpinner offeredMoney = new JSpinner(new SpinnerNumberModel(0, 0, proposer.getMoney(), MONEY_STEP));
        JSpinner requestedMoney = new JSpinner(new SpinnerNumberModel(0, 0, MAX_REQUESTED_MONEY, MONEY_STEP));

        Runnable reloadRequested = () -> {
            requestedModel.clear();
            Player selected = (Player) receiver.getSelectedItem();

            if (selected != null) {
                selected.getProperties().forEach(requestedModel::addElement);
            }
        };
        receiver.addActionListener(event -> reloadRequested.run());
        reloadRequested.run();

        JPanel lists = new JPanel(new GridLayout(1, 2, 12, 0));
        lists.add(titled(OFFER_TITLE, new JScrollPane(offered)));
        lists.add(titled(REQUEST_TITLE, new JScrollPane(requested)));

        JPanel money = new JPanel(new GridLayout(2, 2, 8, 6));
        money.add(new JLabel(OFFER_MONEY_LABEL));
        money.add(offeredMoney);
        money.add(new JLabel(REQUEST_MONEY_LABEL));
        money.add(requestedMoney);

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(6, 6, 6, 6));
        panel.add(titled(RECEIVER_TITLE, receiver), BorderLayout.NORTH);
        panel.add(lists, BorderLayout.CENTER);
        panel.add(money, BorderLayout.SOUTH);
        panel.setPreferredSize(new java.awt.Dimension(560, 360));

        int answer = JOptionPane.showConfirmDialog(owner, panel, TITLE,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (answer != JOptionPane.OK_OPTION || receiver.getSelectedItem() == null) {
            return null;
        }

        Trade trade = proposer.proposeTrade((Player) receiver.getSelectedItem());
        offered.getSelectedValuesList().forEach(trade::addOffered);
        requested.getSelectedValuesList().forEach(trade::addRequested);
        trade.setOfferedMoney((Integer) offeredMoney.getValue());
        trade.setRequestedMoney((Integer) requestedMoney.getValue());

        return trade;
    }

    private static JPanel titled(String title, java.awt.Component content) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        JLabel label = new JLabel(title);
        label.setFont(Theme.BODY_BOLD);
        panel.add(label, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);

        return panel;
    }
}
