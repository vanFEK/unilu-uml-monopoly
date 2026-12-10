package lu.uni.modelling.monopoly;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import lu.uni.modelling.monopoly.cli.ConsoleController;
import lu.uni.modelling.monopoly.cli.ConsoleIO;
import lu.uni.modelling.monopoly.cli.ConsoleView;
import lu.uni.modelling.monopoly.cli.InputClosedException;
import lu.uni.modelling.monopoly.control.BotController;
import lu.uni.modelling.monopoly.control.PlayerController;
import lu.uni.modelling.monopoly.game.Dice;
import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.gui.GuiLauncher;
import lu.uni.modelling.monopoly.player.TokenType;

public final class Main {

    private static final String BANNER = "=== MONOPOLY - Modelling with UML project ===";
    private static final String OPTION_GUI = "--gui";
    private static final String OPTION_HELP = "--help";
    private static final String OPTION_HELP_SHORT = "-h";
    private static final String OPTION_SEED = "--seed";
    private static final String OPTION_MAX_ROUNDS = "--max-rounds";
    private static final String OPTION_BOT_DELAY = "--bot-delay";
    private static final String OPTION_PLAYERS = "--players";
    private static final String BOT_SUFFIX = "bot";
    private static final long DEFAULT_BOT_DELAY = 700;
    private static final String INPUT_CLOSED = "The input was closed, the game stops.";

    private Main() {
    }

    public static void main(String[] args) {
        Options options = Options.parse(args);

        if (options.help) {
            printHelp();
            return;
        }

        if (options.gui || (args.length == 0 && System.console() == null)) {
            GuiLauncher.launch(options.seed, options.maxRounds, options.botDelay);
            return;
        }

        ConsoleIO io = new ConsoleIO(System.in, System.out);
        Random random = options.seed == null ? new Random() : new Random(options.seed);
        MonopolyGame game = new MonopolyGame(new Dice(random), random);
        game.addListener(new ConsoleView(io));
        game.setMaxRounds(options.maxRounds);

        io.println(BANNER);

        try {
            if (options.players.isEmpty()) {
                setUpInteractively(game, io);
            } else {
                setUpFromOptions(game, io, options.players);
            }

            game.start();
            game.play();
        } catch (InputClosedException exception) {
            io.println("");
            io.println(INPUT_CLOSED);
        }
    }

    private static void setUpInteractively(MonopolyGame game, ConsoleIO io) {
        int count = io.askInt("Number of players (2-8): ", MonopolyGame.MIN_PLAYERS, MonopolyGame.MAX_PLAYERS);
        List<TokenType> freeTokens = new ArrayList<>(Arrays.asList(TokenType.values()));

        for (int i = 1; i <= count; i++) {
            String name = io.ask("Name of player " + i + ": ");

            while (name.isBlank() || isNameTaken(game, name)) {
                name = io.ask("The name must be unique and not empty. Name of player " + i + ": ");
            }

            TokenType token = null;

            while (token == null) {
                token = io.choose("Choose a token for " + name + ":", freeTokens);
            }

            freeTokens.remove(token);
            boolean bot = io.askYesNo("Is " + name + " a computer player?");
            game.addPlayer(name, token, bot ? new BotController() : new ConsoleController(io));
        }
    }

    private static boolean isNameTaken(MonopolyGame game, String name) {
        return game.getPlayers().stream().anyMatch(player -> player.getName().equalsIgnoreCase(name.trim()));
    }

    private static void setUpFromOptions(MonopolyGame game, ConsoleIO io,
                                         List<String> specs) {
        TokenType[] tokens = TokenType.values();

        for (int i = 0; i < specs.size(); i++) {
            String[] parts = specs.get(i).split(":");
            boolean bot = parts.length > 1 && parts[1].equalsIgnoreCase(BOT_SUFFIX);
            PlayerController controller = bot ? new BotController() : new ConsoleController(io);
            game.addPlayer(parts[0], tokens[i], controller);
        }
    }

    private static void printHelp() {
        System.out.println("""
                Usage: java -jar monopoly.jar [options]

                  --gui                   open the graphical interface
                  --players A,B:bot,C     player names; add :bot for a computer player
                  --seed N                fixed random seed (repeatable dice and cards)
                  --max-rounds N          end after N rounds, richest player wins
                  --bot-delay MS          pause of computer players in the window (default 700)
                  --help                  show this help

                Without --players the console asks for the players.""");
    }

    private static final class Options {

        private boolean gui;
        private boolean help;
        private Long seed;
        private int maxRounds;
        private long botDelay = DEFAULT_BOT_DELAY;
        private final List<String> players = new ArrayList<>();

        private static Options parse(String[] args) {
            Options options = new Options();

            for (int i = 0; i < args.length; i++) {
                switch (args[i]) {
                    case OPTION_GUI -> options.gui = true;
                    case OPTION_HELP, OPTION_HELP_SHORT -> options.help = true;
                    case OPTION_SEED -> options.seed = Long.parseLong(args[++i]);
                    case OPTION_MAX_ROUNDS -> options.maxRounds = Integer.parseInt(args[++i]);
                    case OPTION_BOT_DELAY -> options.botDelay = Long.parseLong(args[++i]);
                    case OPTION_PLAYERS -> options.players.addAll(Arrays.asList(args[++i].split(",")));
                    default -> {
                        System.out.println("Unknown option: " + args[i]);
                        options.help = true;
                    }
                }
            }

            return options;
        }
    }
}
