package lu.uni.modelling.monopoly.gui.view;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import lu.uni.modelling.monopoly.board.square.GoSquare;
import lu.uni.modelling.monopoly.board.square.JailSquare;
import lu.uni.modelling.monopoly.board.square.OwnableSquare;
import lu.uni.modelling.monopoly.board.square.Square;
import lu.uni.modelling.monopoly.board.square.StreetProperty;
import lu.uni.modelling.monopoly.board.square.TaxSquare;
import lu.uni.modelling.monopoly.game.GameState;
import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public record GameSnapshot(List<SquareView> squares, List<PlayerView> players,
                    int currentPlayer, int firstDie, int secondDie,
                    int round, int houses, int hotels,
                    boolean finished) {

    record SquareView(int index, String name, String detail,
                      Color groupColor, int ownerColor, int level,
                      boolean mortgaged) {
    }

    record PlayerView(String name, String token, int color,
                      int money, int netWorth, int position,
                      String squareName, boolean inJail, boolean bankrupt,
                      int properties, int jailCards) {
    }

    private static final String TAX_DETAIL = "Pay $%d";
    private static final String GO_DETAIL = "Collect $" + GoSquare.SALARY;
    private static final String JAIL_DETAIL = "Just visiting";

    public static GameSnapshot of(MonopolyGame game, Map<Player, Integer> colors) {
        List<SquareView> squares = new ArrayList<>();

        for (Square square : game.getBoard().getSquares()) {
            squares.add(square(square, colors));
        }

        List<PlayerView> players = new ArrayList<>();
        int current = -1;
        List<Player> all = game.getPlayers();

        for (int i = 0; i < all.size(); i++) {
            Player player = all.get(i);

            if (game.getState() != GameState.SETUP && player == game.getCurrentPlayer()) {
                current = i;
            }

            players.add(new PlayerView(player.getName(), player.getToken().getLabel(), colors.getOrDefault(player, i),
                    player.getMoney(), player.getNetWorth(), player.getPosition(),
                    player.getPiece().getSquare().getName(), player.isInJail(), player.isBankrupt(),
                    player.getProperties().size(), player.getJailCards().size()));
        }

        return new GameSnapshot(squares, players, current,
                game.getDice().getFirstDie(), game.getDice().getSecondDie(),
                game.getRoundsPlayed() + 1, game.getBank().getAvailableHouses(), game.getBank().getAvailableHotels(),
                game.getState() == GameState.FINISHED);
    }

    private static SquareView square(Square square, Map<Player, Integer> colors) {
        Color group = null;
        int owner = -1;
        int level = 0;
        boolean mortgaged = false;
        String detail = "";

        if (square instanceof OwnableSquare property) {
            detail = "$" + property.getPrice();
            mortgaged = property.isMortgaged();

            if (property.getOwner() != null) {
                owner = colors.getOrDefault(property.getOwner(), 0);
            }
        }

        if (square instanceof StreetProperty street) {
            group = Theme.GROUP_COLORS.get(street.getColorGroup().getColor());
            level = street.getLevel();
        }

        if (square instanceof TaxSquare tax) {
            detail = String.format(TAX_DETAIL, tax.getAmount());
        }

        if (square instanceof GoSquare) {
            detail = GO_DETAIL;
        }

        if (square instanceof JailSquare) {
            detail = JAIL_DETAIL;
        }

        return new SquareView(square.getIndex(), square.getName(), detail, group, owner, level, mortgaged);
    }
}
