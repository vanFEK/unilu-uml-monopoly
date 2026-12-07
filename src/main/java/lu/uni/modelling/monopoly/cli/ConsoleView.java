package lu.uni.modelling.monopoly.cli;

import java.util.Comparator;

import lu.uni.modelling.monopoly.board.square.OwnableSquare;
import lu.uni.modelling.monopoly.board.square.StreetProperty;
import lu.uni.modelling.monopoly.control.GameListener;
import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public class ConsoleView implements GameListener {

    private static final String STANDINGS_TITLE = "Final standings:";
    private static final String INDENT = "  ";
    private static final String BANKRUPT_FORMAT = "%s - bankrupt";
    private static final String PLAYER_FORMAT = "%s (%s) - $%d, net worth $%d, on %s%s";
    private static final String IN_JAIL_TEXT = ", in jail";
    private static final String GROUP_FORMAT = " [%s]";
    private static final String HOTEL_TEXT = " hotel";
    private static final String HOUSES_FORMAT = " %d house(s)";
    private static final String MORTGAGED_TEXT = " (mortgaged)";

    private final ConsoleIO io;

    public ConsoleView(ConsoleIO io) {
        this.io = io;
    }

    @Override
    public void onMessage(String message) {
        this.io.println(message);
    }

    @Override
    public void onGameOver(Player winner, MonopolyGame game) {
        this.io.println("");
        this.io.println(STANDINGS_TITLE);
        game.getPlayers().stream()
                .sorted(Comparator.comparingInt(Player::getNetWorth).reversed())
                .forEach(player -> this.io.println(INDENT + describe(player)));
    }

    public static String describe(Player player) {
        if (player.isBankrupt()) {
            return String.format(BANKRUPT_FORMAT, player.getName());
        }

        String jail = player.isInJail() ? IN_JAIL_TEXT : "";

        return String.format(PLAYER_FORMAT, player.getName(), player.getToken().getLabel(), player.getMoney(),
                player.getNetWorth(), player.getPiece().getSquare().getName(), jail);
    }

    public static String describe(OwnableSquare property) {
        StringBuilder text = new StringBuilder(property.getName());

        if (property instanceof StreetProperty street) {
            text.append(String.format(GROUP_FORMAT, street.getColorGroup().getColor()));

            if (street.hasHotel()) {
                text.append(HOTEL_TEXT);
            } else if (street.getHouseCount() > 0) {
                text.append(String.format(HOUSES_FORMAT, street.getHouseCount()));
            }
        }

        if (property.isMortgaged()) {
            text.append(MORTGAGED_TEXT);
        }

        return text.toString();
    }
}
