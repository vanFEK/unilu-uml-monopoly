package lu.uni.modelling.monopoly.gui;

import java.awt.BorderLayout;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.stream.Collectors;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import lu.uni.modelling.monopoly.control.GameListener;
import lu.uni.modelling.monopoly.game.Dice;
import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.gui.view.BoardPanel;
import lu.uni.modelling.monopoly.gui.view.GameSnapshot;
import lu.uni.modelling.monopoly.gui.view.SidePanel;
import lu.uni.modelling.monopoly.gui.view.Theme;
import lu.uni.modelling.monopoly.player.Player;

public class MonopolyFrame extends JFrame implements GameListener {

    private static final String GAME_OVER_TITLE = "Game over";

    private static final String WINDOW_TITLE = "Monopoly - Modelling with UML";
    private static final String WINNER_TEXT = "%s wins the game!";
    private static final String WINNER_PROMPT = "<b>" + WINNER_TEXT + "</b>";
    private static final String BANKRUPT_STANDING = "%s  -  bankrupt";
    private static final String NET_WORTH_STANDING = "%s  -  net worth $%d";
    private static final int ANIMATION_TIMEOUT_SECONDS = 10;

    private final MonopolyGame game;
    private final BoardPanel board = new BoardPanel();
    private final SidePanel side = new SidePanel();
    private final BlockingQueue<UserAction> actions = new LinkedBlockingQueue<>();
    private final Map<Player, Integer> colors = new HashMap<>();

    MonopolyFrame(MonopolyGame game) {
        super(WINDOW_TITLE);
        this.game = game;
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        this.getContentPane().setBackground(Theme.TABLE);
        this.setLayout(new BorderLayout());
        this.add(this.board, BorderLayout.CENTER);
        this.add(this.side, BorderLayout.EAST);
        this.side.setActionHandler(this.actions::offer);
        this.pack();
        this.setLocationRelativeTo(null);
    }

    void assignColor(Player player, int color) {
        this.colors.put(player, color);
    }

    UserAction request(String prompt, Set<UserAction> allowed,
                       UserAction primary, String endLabel) {
        this.actions.clear();
        Edt.run(() -> {
            this.side.setPrompt(prompt);
            this.side.setAvailable(allowed, primary, endLabel);
        });

        UserAction chosen;

        while (true) {
            try {
                chosen = this.actions.take();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return UserAction.END_TURN;
            }

            if (allowed.contains(chosen)) {
                break;
            }
        }

        Edt.run(() -> {
            this.side.setAvailable(EnumSet.noneOf(UserAction.class), null, SidePanel.END_TURN_LABEL);
            this.side.setPrompt(SidePanel.PLAYING_PROMPT);
        });

        return chosen;
    }

    @Override
    public void onMessage(String message) {
        SwingUtilities.invokeLater(() -> this.side.appendLog(message));
    }

    @Override
    public void onDiceRolled(Player player, Dice dice) {
        if (!SwingUtilities.isEventDispatchThread()) {
            this.waitFor(done -> this.board.rollDice(done));
        }

        this.refresh();
    }

    @Override
    public void onPlayerMoved(Player player, int from,
                              int to, int direction) {
        if (SwingUtilities.isEventDispatchThread()) {
            return;
        }

        this.waitFor(done -> this.board.animate(player.getName(), from, to, direction, done));
    }

    private void waitFor(java.util.function.Consumer<Runnable> animation) {
        CountDownLatch finished = new CountDownLatch(1);
        SwingUtilities.invokeLater(() -> animation.accept(finished::countDown));

        try {
            finished.await(ANIMATION_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void onStateChanged(MonopolyGame game) {
        this.refresh();
    }

    @Override
    public void onGameOver(Player winner, MonopolyGame game) {
        this.refresh();
        String standings = game.getPlayers().stream()
                .sorted(Comparator.comparingInt(Player::getNetWorth).reversed())
                .map(player -> player.isBankrupt()
                        ? String.format(BANKRUPT_STANDING, player.getName())
                        : String.format(NET_WORTH_STANDING, player.getName(), player.getNetWorth()))
                .collect(Collectors.joining("\n"));
        String message = String.format(WINNER_TEXT, winner.getName()) + "\n\n" + standings;

        SwingUtilities.invokeLater(() -> {
            this.side.setPrompt(String.format(WINNER_PROMPT, winner.getName()));
            JOptionPane.showMessageDialog(this, message, GAME_OVER_TITLE, JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void refresh() {
        GameSnapshot snapshot = GameSnapshot.of(this.game, this.colors);
        SwingUtilities.invokeLater(() -> {
            this.board.update(snapshot);
            this.side.update(snapshot);
        });
    }
}
