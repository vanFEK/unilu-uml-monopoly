package lu.uni.modelling.monopoly.gui;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import javax.swing.JOptionPane;

import lu.uni.modelling.monopoly.board.square.JailSquare;
import lu.uni.modelling.monopoly.board.square.OwnableSquare;
import lu.uni.modelling.monopoly.board.square.StreetProperty;
import lu.uni.modelling.monopoly.control.JailChoice;
import lu.uni.modelling.monopoly.control.PlayerController;
import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.game.Trade;
import lu.uni.modelling.monopoly.game.Turn;
import lu.uni.modelling.monopoly.gui.dialog.ManageDialog;
import lu.uni.modelling.monopoly.gui.dialog.TradeDialog;
import lu.uni.modelling.monopoly.gui.view.SidePanel;
import lu.uni.modelling.monopoly.player.Player;

public class GuiController implements PlayerController {

    private static final String AUCTION_TITLE = "Auction";
    private static final String JAIL_TITLE = "Jail";
    private static final String TRADE_OFFER_TITLE = "Trade offer";
    private static final String PAY_BAIL_OPTION = "Pay $" + JailSquare.BAIL + " bail";
    private static final String ROLL_FOR_DOUBLE_OPTION = "Roll for a double";
    private static final String USE_CARD_OPTION = "Use jail card";

    private static final String ROLL_PROMPT = "<b>%s</b>, roll the dice.";
    private static final String SALE_PROMPT = "<b>%s</b> is for sale.<br>Price $%d%s%s";
    private static final String RENT_DETAIL = " · base rent $%d";
    private static final String GROUP_DETAIL = " · %s group";
    private static final String BID_QUESTION = "%s, your bid for %s?\nHighest bid: $%d   Your money: $%d\n"
            + "Enter 0 or cancel to withdraw.";
    private static final String JAIL_QUESTION = "%s is in jail. How do you want to get out?";
    private static final String MANAGE_PROMPT = "<b>%s</b>, you can manage your properties or propose a trade.%s";
    private static final String DOUBLE_HINT = "<br>You rolled a double: roll again when ready.";
    private static final String TRADE_QUESTION = "%s.\n\n%s, do you accept?";

    private static final int PAY_BAIL_INDEX = 0;
    private static final int USE_CARD_INDEX = 2;

    private final MonopolyFrame frame;

    GuiController(MonopolyFrame frame) {
        this.frame = frame;
    }

    @Override
    public void waitForRoll(Player player, MonopolyGame game) {
        this.frame.request(String.format(ROLL_PROMPT, player.getName()),
                EnumSet.of(UserAction.ROLL), UserAction.ROLL, SidePanel.END_TURN_LABEL);
    }

    @Override
    public boolean wantsToBuy(Player player, OwnableSquare property, MonopolyGame game) {
        String group = property instanceof StreetProperty street
                ? String.format(GROUP_DETAIL, street.getColorGroup().getColor().name().toLowerCase().replace('_', ' '))
                : "";
        String rent = property instanceof StreetProperty street ? String.format(RENT_DETAIL, street.getRent(0)) : "";
        String prompt = String.format(SALE_PROMPT, property.getName(), property.getPrice(), rent, group);
        UserAction action = this.frame.request(prompt, EnumSet.of(UserAction.BUY, UserAction.AUCTION),
                UserAction.BUY, SidePanel.END_TURN_LABEL);

        return action == UserAction.BUY;
    }

    @Override
    public int askBid(Player bidder, OwnableSquare property,
                      int highestBid, MonopolyGame game) {
        String question = String.format(BID_QUESTION, bidder.getName(), property.getName(), highestBid, bidder.getMoney());

        return Edt.call(() -> {
            String answer = JOptionPane.showInputDialog(this.frame, question, AUCTION_TITLE, JOptionPane.QUESTION_MESSAGE);

            try {
                return answer == null ? 0 : Integer.parseInt(answer.trim());
            } catch (NumberFormatException exception) {
                return 0;
            }
        });
    }

    @Override
    public JailChoice chooseJailAction(Player player, MonopolyGame game) {
        List<String> options = new ArrayList<>(List.of(PAY_BAIL_OPTION, ROLL_FOR_DOUBLE_OPTION));

        if (!player.getJailCards().isEmpty()) {
            options.add(USE_CARD_OPTION);
        }

        String question = String.format(JAIL_QUESTION, player.getName());
        int choice = Edt.call(() -> JOptionPane.showOptionDialog(this.frame, question, JAIL_TITLE,
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null,
                options.toArray(), ROLL_FOR_DOUBLE_OPTION));

        if (choice == PAY_BAIL_INDEX) {
            return JailChoice.PAY_BAIL;
        }

        if (choice == USE_CARD_INDEX) {
            return JailChoice.USE_CARD;
        }

        return JailChoice.ROLL_FOR_DOUBLE;
    }

    @Override
    public void manageTurn(Player player, MonopolyGame game) {
        while (true) {
            Turn turn = game.getCurrentTurn();
            boolean again = turn != null && turn.canRollAgain();
            String label = again ? SidePanel.ROLL_AGAIN_LABEL : SidePanel.END_TURN_LABEL;
            String prompt = String.format(MANAGE_PROMPT, player.getName(), again ? DOUBLE_HINT : "");
            UserAction action = this.frame.request(prompt,
                    EnumSet.of(UserAction.MANAGE, UserAction.TRADE, UserAction.END_TURN), UserAction.END_TURN, label);

            if (action == UserAction.MANAGE) {
                Edt.run(() -> new ManageDialog(this.frame, player).setVisible(true));
            } else if (action == UserAction.TRADE) {
                Trade trade = Edt.call(() -> TradeDialog.compose(this.frame, player, game));

                if (trade != null) {
                    game.proposeTrade(trade);
                }
            } else {
                return;
            }
        }
    }

    @Override
    public boolean respondToTrade(Player receiver, Trade trade, MonopolyGame game) {
        String question = String.format(TRADE_QUESTION, trade.describe(), receiver.getName());

        return Edt.call(() -> JOptionPane.showConfirmDialog(this.frame, question, TRADE_OFFER_TITLE,
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION);
    }
}
