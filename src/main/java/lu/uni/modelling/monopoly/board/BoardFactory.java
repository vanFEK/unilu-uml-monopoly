package lu.uni.modelling.monopoly.board;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import lu.uni.modelling.monopoly.board.square.CardSquare;
import lu.uni.modelling.monopoly.board.square.FreeParkingSquare;
import lu.uni.modelling.monopoly.board.square.GoSquare;
import lu.uni.modelling.monopoly.board.square.GoToJailSquare;
import lu.uni.modelling.monopoly.board.square.JailSquare;
import lu.uni.modelling.monopoly.board.square.Square;
import lu.uni.modelling.monopoly.board.square.StreetProperty;
import lu.uni.modelling.monopoly.board.square.TaxSquare;
import lu.uni.modelling.monopoly.board.square.TrainStation;
import lu.uni.modelling.monopoly.board.square.Utility;
import lu.uni.modelling.monopoly.card.CardDeck;

public final class BoardFactory {

    private BoardFactory() {
    }

    public static Board createStandardBoard(CardDeck communityChest, CardDeck chance) {
        Map<ColorType, ColorGroup> groups = new EnumMap<>(ColorType.class);
        groups.put(ColorType.BROWN, new ColorGroup(ColorType.BROWN, 50));
        groups.put(ColorType.LIGHT_BLUE, new ColorGroup(ColorType.LIGHT_BLUE, 50));
        groups.put(ColorType.PINK, new ColorGroup(ColorType.PINK, 100));
        groups.put(ColorType.ORANGE, new ColorGroup(ColorType.ORANGE, 100));
        groups.put(ColorType.RED, new ColorGroup(ColorType.RED, 150));
        groups.put(ColorType.YELLOW, new ColorGroup(ColorType.YELLOW, 150));
        groups.put(ColorType.GREEN, new ColorGroup(ColorType.GREEN, 200));
        groups.put(ColorType.DARK_BLUE, new ColorGroup(ColorType.DARK_BLUE, 200));

        List<Square> squares = new ArrayList<>();
        squares.add(new GoSquare(0));
        squares.add(street(groups, ColorType.BROWN, 1, "Mediterranean Avenue", 60, 2, 10, 30, 90, 160, 250));
        squares.add(new CardSquare(2, communityChest));
        squares.add(street(groups, ColorType.BROWN, 3, "Baltic Avenue", 60, 4, 20, 60, 180, 320, 450));
        squares.add(new TaxSquare(4, "Income Tax", 200));
        squares.add(new TrainStation(5, "Reading Railroad"));
        squares.add(street(groups, ColorType.LIGHT_BLUE, 6, "Oriental Avenue", 100, 6, 30, 90, 270, 400, 550));
        squares.add(new CardSquare(7, chance));
        squares.add(street(groups, ColorType.LIGHT_BLUE, 8, "Vermont Avenue", 100, 6, 30, 90, 270, 400, 550));
        squares.add(street(groups, ColorType.LIGHT_BLUE, 9, "Connecticut Avenue", 120, 8, 40, 100, 300, 450, 600));
        squares.add(new JailSquare(10));
        squares.add(street(groups, ColorType.PINK, 11, "St. Charles Place", 140, 10, 50, 150, 450, 625, 750));
        squares.add(new Utility(12, "Electric Company"));
        squares.add(street(groups, ColorType.PINK, 13, "States Avenue", 140, 10, 50, 150, 450, 625, 750));
        squares.add(street(groups, ColorType.PINK, 14, "Virginia Avenue", 160, 12, 60, 180, 500, 700, 900));
        squares.add(new TrainStation(15, "Pennsylvania Railroad"));
        squares.add(street(groups, ColorType.ORANGE, 16, "St. James Place", 180, 14, 70, 200, 550, 750, 950));
        squares.add(new CardSquare(17, communityChest));
        squares.add(street(groups, ColorType.ORANGE, 18, "Tennessee Avenue", 180, 14, 70, 200, 550, 750, 950));
        squares.add(street(groups, ColorType.ORANGE, 19, "New York Avenue", 200, 16, 80, 220, 600, 800, 1000));
        squares.add(new FreeParkingSquare(20));
        squares.add(street(groups, ColorType.RED, 21, "Kentucky Avenue", 220, 18, 90, 250, 700, 875, 1050));
        squares.add(new CardSquare(22, chance));
        squares.add(street(groups, ColorType.RED, 23, "Indiana Avenue", 220, 18, 90, 250, 700, 875, 1050));
        squares.add(street(groups, ColorType.RED, 24, "Illinois Avenue", 240, 20, 100, 300, 750, 925, 1100));
        squares.add(new TrainStation(25, "B&O Railroad"));
        squares.add(street(groups, ColorType.YELLOW, 26, "Atlantic Avenue", 260, 22, 110, 330, 800, 975, 1150));
        squares.add(street(groups, ColorType.YELLOW, 27, "Ventnor Avenue", 260, 22, 110, 330, 800, 975, 1150));
        squares.add(new Utility(28, "Water Works"));
        squares.add(street(groups, ColorType.YELLOW, 29, "Marvin Gardens", 280, 24, 120, 360, 850, 1025, 1200));
        squares.add(new GoToJailSquare(30));
        squares.add(street(groups, ColorType.GREEN, 31, "Pacific Avenue", 300, 26, 130, 390, 900, 1100, 1275));
        squares.add(street(groups, ColorType.GREEN, 32, "North Carolina Avenue", 300, 26, 130, 390, 900, 1100, 1275));
        squares.add(new CardSquare(33, communityChest));
        squares.add(street(groups, ColorType.GREEN, 34, "Pennsylvania Avenue", 320, 28, 150, 450, 1000, 1200, 1400));
        squares.add(new TrainStation(35, "Short Line"));
        squares.add(new CardSquare(36, chance));
        squares.add(street(groups, ColorType.DARK_BLUE, 37, "Park Place", 350, 35, 175, 500, 1100, 1300, 1500));
        squares.add(new TaxSquare(38, "Luxury Tax", 100));
        squares.add(street(groups, ColorType.DARK_BLUE, 39, "Boardwalk", 400, 50, 200, 600, 1400, 1700, 2000));

        return new Board(squares, new ArrayList<>(groups.values()));
    }

    private static StreetProperty street(Map<ColorType, ColorGroup> groups, ColorType color,
                                         int index, String name, int price,
                                         int... rents) {
        StreetProperty street = new StreetProperty(index, name, price, rents);
        groups.get(color).addStreet(street);

        return street;
    }
}
