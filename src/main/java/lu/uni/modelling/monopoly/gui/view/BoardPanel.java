package lu.uni.modelling.monopoly.gui.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;
import javax.swing.Timer;

import lu.uni.modelling.monopoly.board.Board;
import lu.uni.modelling.monopoly.board.square.StreetProperty;
import lu.uni.modelling.monopoly.card.DeckType;
import lu.uni.modelling.monopoly.game.Dice;
import lu.uni.modelling.monopoly.gui.view.GameSnapshot.PlayerView;
import lu.uni.modelling.monopoly.gui.view.GameSnapshot.SquareView;

public class BoardPanel extends JPanel {

    private static final int SIZE = 850;
    private static final int CORNER = 110;
    private static final int EDGE = 70;
    private static final int BAR = 16;
    private static final int TOKEN = 22;
    private static final int MARGIN = 20;
    private static final int SQUARES = Board.SIZE;
    private static final int SIDE_SQUARES = SQUARES / 4;
    private static final int HOP_MILLIS = 130;
    private static final int JUMP_MILLIS = 550;
    private static final int FRAME_MILLIS = 15;
    private static final int DICE_FRAME_MILLIS = 60;
    private static final int DICE_ROLL_MILLIS = 480;
    private static final int HOP_LIFT = 14;
    private static final int JUMP_LIFT = 60;
    private static final String TITLE = "MONOPOLY";
    private static final String MORTGAGED_TEXT = "mortgaged";
    private static final String CHANCE_DECK = DeckType.CHANCE.getLabel();
    private static final String CHEST_DECK = DeckType.COMMUNITY_CHEST.getLabel();
    private static final String STATUS_FORMAT = "Round %d  ·  Bank stock: %d houses, %d hotels";

    private final Map<String, Point2D.Double> moving = new HashMap<>();
    private final Map<String, Integer> pinned = new HashMap<>();
    private final java.util.Random shuffle = new java.util.Random();
    private int[] rollingFaces;
    private GameSnapshot snapshot;

    public BoardPanel() {
        this.setBackground(Theme.TABLE);
        this.setPreferredSize(new Dimension(SIZE + 2 * MARGIN, SIZE + 2 * MARGIN));
    }

    public void update(GameSnapshot snapshot) {
        this.snapshot = snapshot;

        for (PlayerView player : snapshot.players()) {
            Integer shown = this.pinned.get(player.name());

            if (shown != null && (shown == player.position() || player.bankrupt())) {
                this.pinned.remove(player.name());
            }
        }

        this.repaint();
    }

    public void rollDice(Runnable done) {
        long start = System.currentTimeMillis();
        Timer timer = new Timer(DICE_FRAME_MILLIS, null);
        timer.addActionListener(event -> {
            if (System.currentTimeMillis() - start >= DICE_ROLL_MILLIS) {
                timer.stop();
                this.rollingFaces = null;
                this.repaint();
                done.run();
                return;
            }

            this.rollingFaces = new int[] {this.shuffle.nextInt(Dice.SIDES) + 1, this.shuffle.nextInt(Dice.SIDES) + 1};
            this.repaint();
        });
        timer.start();
    }

    public void animate(String name, int from,
                 int to, int direction, Runnable done) {
        if (this.snapshot == null) {
            done.run();
            return;
        }

        List<Integer> path = new ArrayList<>();
        path.add(from);

        if (direction == 0) {
            path.add(to);
        } else {
            int index = from;

            while (index != to && path.size() <= SQUARES) {
                index = Math.floorMod(index + direction, SQUARES);
                path.add(index);
            }
        }

        int hopMillis = direction == 0 ? JUMP_MILLIS : HOP_MILLIS;
        long start = System.currentTimeMillis();
        this.moving.put(name, this.tokenSlot(from, 0));
        Timer timer = new Timer(FRAME_MILLIS, null);
        timer.addActionListener(event -> {
            double elapsed = (System.currentTimeMillis() - start) / (double) hopMillis;
            int hop = (int) elapsed;

            if (hop >= path.size() - 1) {
                timer.stop();
                this.moving.remove(name);
                this.pinned.put(name, to);
                this.repaint();
                done.run();
                return;
            }

            double t = elapsed - hop;
            double eased = t * t * (3 - 2 * t);
            Point2D.Double a = this.tokenSlot(path.get(hop), 0);
            Point2D.Double b = this.tokenSlot(path.get(hop + 1), 0);
            double lift = Math.sin(Math.PI * t) * (direction == 0 ? JUMP_LIFT : HOP_LIFT);
            this.moving.put(name, new Point2D.Double(a.x + (b.x - a.x) * eased,
                    a.y + (b.y - a.y) * eased - lift));
            this.repaint();
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        if (this.snapshot == null) {
            return;
        }

        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        double scale = Math.min(this.getWidth(), this.getHeight()) / (double) (SIZE + 2 * MARGIN);
        double offsetX = (this.getWidth() - (SIZE + 2 * MARGIN) * scale) / 2 + MARGIN * scale;
        double offsetY = (this.getHeight() - (SIZE + 2 * MARGIN) * scale) / 2 + MARGIN * scale;
        g.translate(offsetX, offsetY);
        g.scale(scale, scale);

        g.setColor(Theme.BOARD);
        g.fillRoundRect(0, 0, SIZE, SIZE, 8, 8);

        for (SquareView square : this.snapshot.squares()) {
            this.paintSquare(g, square);
        }

        this.paintCenter(g);
        this.paintTokens(g);

        g.setColor(Theme.OUTLINE);
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(0, 0, SIZE, SIZE, 8, 8);
        g.dispose();
    }

    private void paintSquare(Graphics2D g, SquareView square) {
        Rectangle cell = cellBounds(square.index());
        boolean corner = square.index() % SIDE_SQUARES == 0;
        boolean current = this.isCurrentPlayerOn(square.index());

        g.setColor(corner ? Theme.CORNER : current ? Theme.HIGHLIGHT : Theme.CELL);
        g.fill(cell);

        Rectangle text = new Rectangle(cell);

        if (square.groupColor() != null) {
            Rectangle bar = this.colorBar(square.index(), cell);
            g.setColor(square.groupColor());
            g.fill(bar);
            g.setColor(Theme.GRID_LINE);
            g.draw(bar);
            text = this.withoutBar(square.index(), cell);
        }

        if (square.mortgaged()) {
            g.setColor(new Color(0, 0, 0, 40));
            g.fill(cell);
        }

        g.setColor(Theme.GRID_LINE);
        g.setStroke(new BasicStroke(1));
        g.draw(cell);

        Font nameFont = new Font(Font.SANS_SERIF, Font.BOLD, corner ? 13 : 10);
        this.drawWrapped(g, square.name(), nameFont, Theme.INK, text.x + 6, text.y + 6, text.width - 12);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
        g.setColor(square.mortgaged() ? Theme.HOTEL : Theme.MUTED);
        g.drawString(square.mortgaged() ? MORTGAGED_TEXT : square.detail(), text.x + 6, text.y + text.height - 6);

        if (square.groupColor() != null) {
            this.paintBuildings(g, square, this.colorBar(square.index(), cell));
        }

        if (square.ownerColor() >= 0) {
            g.setColor(Theme.playerColor(square.ownerColor()));
            g.setStroke(new BasicStroke(3));
            g.drawRect(text.x + 2, text.y + 2, text.width - 4, text.height - 4);
            g.setStroke(new BasicStroke(1));
        }
    }

    private void paintBuildings(Graphics2D g, SquareView square, Rectangle bar) {
        int centerX = bar.x + bar.width / 2;
        int centerY = bar.y + bar.height / 2;

        if (square.level() == StreetProperty.HOTEL_LEVEL) {
            g.setColor(Theme.HOTEL);
            g.fillRect(centerX - 9, centerY - 5, 18, 10);
            g.setColor(Theme.OUTLINE);
            g.drawRect(centerX - 9, centerY - 5, 18, 10);
            return;
        }

        boolean horizontal = bar.width > bar.height;
        int count = square.level();
        int step = 12;
        int first = -(count - 1) * step / 2;

        for (int i = 0; i < count; i++) {
            int x = horizontal ? centerX + first + i * step - 5 : centerX - 5;
            int y = horizontal ? centerY - 5 : centerY + first + i * step - 5;
            g.setColor(Theme.HOUSE);
            g.fillRect(x, y, 10, 10);
            g.setColor(Theme.OUTLINE);
            g.drawRect(x, y, 10, 10);
        }
    }

    private void paintTokens(Graphics2D g) {
        Map<Integer, Integer> slots = new HashMap<>();
        List<PlayerView> flying = new ArrayList<>();

        for (PlayerView player : this.snapshot.players()) {
            if (player.bankrupt()) {
                continue;
            }

            if (this.moving.containsKey(player.name())) {
                flying.add(player);
                continue;
            }

            int index = this.pinned.getOrDefault(player.name(), player.position());
            int slot = slots.merge(index, 1, Integer::sum) - 1;
            Point2D.Double point = this.tokenSlot(index, slot);
            this.drawToken(g, player, point.x, point.y);
        }

        for (PlayerView player : flying) {
            Point2D.Double point = this.moving.get(player.name());
            this.drawToken(g, player, point.x, point.y);
        }

        g.setStroke(new BasicStroke(1));
    }

    private Point2D.Double tokenSlot(int index, int slot) {
        Rectangle cell = cellBounds(index);
        SquareView square = this.snapshot.squares().get(index);
        Rectangle area = square.groupColor() != null ? this.withoutBar(index, cell) : cell;
        double x = area.x + area.width - TOKEN - 4 - (slot % 3) * (TOKEN - 6);
        double y = area.y + area.height - TOKEN - 4 - (slot / 3) * (TOKEN - 6);

        return new Point2D.Double(x, y);
    }

    private void drawToken(Graphics2D g, PlayerView player, double x, double y) {
        int dx = (int) Math.round(x);
        int dy = (int) Math.round(y);
        g.setColor(new Color(0, 0, 0, 70));
        g.fillOval(dx + 1, dy + 2, TOKEN, TOKEN);
        g.setColor(Theme.playerColor(player.color()));
        g.fillOval(dx, dy, TOKEN, TOKEN);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        g.drawOval(dx, dy, TOKEN, TOKEN);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        String initial = player.name().substring(0, 1).toUpperCase();
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(initial, dx + (TOKEN - metrics.stringWidth(initial)) / 2, dy + 15);

        if (player.inJail() && !this.moving.containsKey(player.name())) {
            g.setColor(Theme.OUTLINE);
            g.setStroke(new BasicStroke(1.5f));

            for (int bar = 1; bar <= 3; bar++) {
                int bx = dx + bar * TOKEN / 4;
                g.drawLine(bx, dy + 2, bx, dy + TOKEN - 2);
            }
        }
    }

    private void paintCenter(Graphics2D g) {
        int start = CORNER;
        int size = SIZE - 2 * CORNER;
        g.setColor(Theme.BOARD_CENTER);
        g.fillRect(start, start, size, size);

        AffineTransform saved = g.getTransform();
        g.translate(SIZE / 2.0, 250);
        g.rotate(Math.toRadians(-8));
        Font titleFont = new Font(Font.SANS_SERIF, Font.BOLD, 54);
        g.setFont(titleFont);
        FontMetrics metrics = g.getFontMetrics();
        int width = metrics.stringWidth(TITLE) + 48;
        g.setColor(Color.WHITE);
        g.fillRect(-width / 2, -38, width, 76);
        g.setColor(Theme.TITLE_RED);
        g.setStroke(new BasicStroke(4));
        g.drawRect(-width / 2, -38, width, 76);
        g.drawString(TITLE, -metrics.stringWidth(TITLE) / 2, 19);
        g.setTransform(saved);

        if (this.rollingFaces != null) {
            this.paintDie(g, SIZE / 2 - 90, 352, this.rollingFaces[0]);
            this.paintDie(g, SIZE / 2 - 10, 366, this.rollingFaces[1]);
        } else if (this.snapshot.firstDie() > 0) {
            this.paintDie(g, SIZE / 2 - 90, 360, this.snapshot.firstDie());
            this.paintDie(g, SIZE / 2 - 10, 360, this.snapshot.secondDie());
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
            g.setColor(Theme.INK);
            g.drawString("= " + (this.snapshot.firstDie() + this.snapshot.secondDie()), SIZE / 2 + 70, 403);
        }

        this.paintDeck(g, SIZE / 2 - 170, 470, CHANCE_DECK, new Color(0xF7941D), -4);
        this.paintDeck(g, SIZE / 2 + 20, 470, CHEST_DECK, new Color(0xAAE0FA), 4);

        g.setFont(Theme.BODY);
        g.setColor(Theme.MUTED);
        String status = String.format(STATUS_FORMAT, this.snapshot.round(), this.snapshot.houses(), this.snapshot.hotels());
        FontMetrics bodyMetrics = g.getFontMetrics();
        g.drawString(status, (SIZE - bodyMetrics.stringWidth(status)) / 2, 640);
    }

    private void paintDie(Graphics2D g, int x, int y, int value) {
        g.setColor(Theme.OUTLINE);
        g.fillRoundRect(x, y + 4, 64, 64, 14, 14);
        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, 64, 64, 14, 14);
        g.setColor(Theme.OUTLINE);
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(x, y, 64, 64, 14, 14);

        int[][] pips = switch (value) {
            case 1 -> new int[][] {{1, 1}};
            case 2 -> new int[][] {{0, 0}, {2, 2}};
            case 3 -> new int[][] {{0, 0}, {1, 1}, {2, 2}};
            case 4 -> new int[][] {{0, 0}, {2, 0}, {0, 2}, {2, 2}};
            case 5 -> new int[][] {{0, 0}, {2, 0}, {1, 1}, {0, 2}, {2, 2}};
            default -> new int[][] {{0, 0}, {2, 0}, {0, 1}, {2, 1}, {0, 2}, {2, 2}};
        };

        for (int[] pip : pips) {
            g.fillOval(x + 10 + pip[0] * 16, y + 10 + pip[1] * 16, 12, 12);
        }
    }

    private void paintDeck(Graphics2D g, int x, int y, String label, Color color, int degrees) {
        AffineTransform saved = g.getTransform();
        g.rotate(Math.toRadians(degrees), x + 75, y + 48);
        g.setColor(color);
        g.fillRoundRect(x, y, 150, 96, 14, 14);
        g.setColor(Theme.OUTLINE);
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(x, y, 150, 96, 14, 14);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, label.length() > 8 ? 15 : 20));
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(label, x + (150 - metrics.stringWidth(label)) / 2, y + 54);
        g.setTransform(saved);
    }

    private void drawWrapped(Graphics2D g, String text, Font font,
                             Color color, int x, int y, int width) {
        Font fitted = font;

        for (String word : text.split(" ")) {
            while (g.getFontMetrics(fitted).stringWidth(word) > width && fitted.getSize2D() > 7) {
                fitted = fitted.deriveFont(fitted.getSize2D() - 0.5f);
            }
        }

        g.setFont(fitted);
        g.setColor(color);
        FontMetrics metrics = g.getFontMetrics();
        StringBuilder line = new StringBuilder();
        int baseline = y + metrics.getAscent();

        for (String word : text.split(" ")) {
            String candidate = line.isEmpty() ? word : line + " " + word;

            if (metrics.stringWidth(candidate) > width && !line.isEmpty()) {
                g.drawString(line.toString(), x, baseline);
                baseline += metrics.getHeight() - 1;
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(candidate);
            }
        }

        g.drawString(line.toString(), x, baseline);
    }

    private boolean isCurrentPlayerOn(int index) {
        int current = this.snapshot.currentPlayer();

        if (current < 0 || this.snapshot.finished()) {
            return false;
        }

        return this.snapshot.players().get(current).position() == index;
    }

    private Rectangle colorBar(int index, Rectangle cell) {
        if (index < 10) {
            return new Rectangle(cell.x, cell.y, cell.width, BAR);
        }

        if (index < 20) {
            return new Rectangle(cell.x + cell.width - BAR, cell.y, BAR, cell.height);
        }

        if (index < 30) {
            return new Rectangle(cell.x, cell.y + cell.height - BAR, cell.width, BAR);
        }

        return new Rectangle(cell.x, cell.y, BAR, cell.height);
    }

    private Rectangle withoutBar(int index, Rectangle cell) {
        if (index < 10) {
            return new Rectangle(cell.x, cell.y + BAR, cell.width, cell.height - BAR);
        }

        if (index < 20) {
            return new Rectangle(cell.x, cell.y, cell.width - BAR, cell.height);
        }

        if (index < 30) {
            return new Rectangle(cell.x, cell.y, cell.width, cell.height - BAR);
        }

        return new Rectangle(cell.x + BAR, cell.y, cell.width - BAR, cell.height);
    }

    static Rectangle cellBounds(int index) {
        int row;
        int column;

        if (index <= 10) {
            row = 10;
            column = 10 - index;
        } else if (index <= 20) {
            row = 10 - (index - 10);
            column = 0;
        } else if (index <= 30) {
            row = 0;
            column = index - 20;
        } else {
            row = index - 30;
            column = 10;
        }

        return new Rectangle(offset(column), offset(row), length(column), length(row));
    }

    private static int offset(int slot) {
        if (slot == 0) {
            return 0;
        }

        return CORNER + (slot - 1) * EDGE;
    }

    private static int length(int slot) {
        if (slot == 0 || slot == 10) {
            return CORNER;
        }

        return EDGE;
    }
}
