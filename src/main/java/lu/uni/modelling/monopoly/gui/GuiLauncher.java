package lu.uni.modelling.monopoly.gui;

import java.util.List;
import java.util.Random;

import javax.swing.SwingUtilities;

import lu.uni.modelling.monopoly.control.BotController;
import lu.uni.modelling.monopoly.control.PlayerController;
import lu.uni.modelling.monopoly.game.Dice;
import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.gui.dialog.SetupDialog.PlayerSetup;
import lu.uni.modelling.monopoly.gui.dialog.SetupDialog;
import lu.uni.modelling.monopoly.player.Player;

public final class GuiLauncher {

    private static final String ENGINE_THREAD_NAME = "monopoly-engine";

    private GuiLauncher() {
    }

    public static void launch(Long seed, int maxRounds, long botDelay) {
        SwingUtilities.invokeLater(() -> {
            List<PlayerSetup> setups = SetupDialog.ask();

            if (setups.isEmpty()) {
                System.exit(0);
            }

            Random random = seed == null ? new Random() : new Random(seed);
            MonopolyGame game = new MonopolyGame(new Dice(random), random);
            game.setMaxRounds(maxRounds);
            MonopolyFrame frame = new MonopolyFrame(game);
            game.addListener(frame);

            for (int i = 0; i < setups.size(); i++) {
                PlayerSetup setup = setups.get(i);
                PlayerController controller = setup.bot()
                        ? new BotController(botDelay)
                        : new GuiController(frame);
                Player player = game.addPlayer(setup.name(), setup.token(), controller);
                frame.assignColor(player, i);
            }

            frame.setVisible(true);
            Thread engine = new Thread(() -> {
                game.start();
                game.play();
            }, ENGINE_THREAD_NAME);
            engine.setDaemon(true);
            engine.start();
        });
    }
}
