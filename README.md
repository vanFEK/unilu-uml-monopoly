# Monopoly – Modelling with UML project

Java implementation of the board game Monopoly, built from our UML design
(class, use case, sequence, activity and state machine diagrams).

**Team:** Ivan Zheba (026045730A), Nolan Lutz-Sbaragli (0256006216),
Marwane TEMSAMANI (0232496737), Jérémy Moreira (02538748301)

The game can be played in a **graphical window** (Swing) or in the **console**.
Any player can be a human or a computer player (bot), so the game can also
play itself for a demo.

## Requirements

- Java 17 or newer (JDK, so that `javac` is available)
- Maven 3.8+ only if you want to build the jar or run the unit tests

## Running the game

### Option 1 – the ready jar

```sh
java -jar dist/monopoly.jar --gui          # graphical window
java -jar dist/monopoly.jar                # console game
```

Double-clicking `dist/monopoly.jar` also opens the graphical window.
To build the jar yourself: `mvn package` (it is written to `target/monopoly.jar`).

### Option 2 – without Maven

```sh
./run.sh --gui          # macOS / Linux
run.bat --gui           # Windows
```

The scripts compile the sources with `javac` into `out/` and start the game.

### Command line options

| Option | Meaning |
|---|---|
| `--gui` | open the graphical window |
| `--players Ivan,Nolan:bot,Marwane:bot` | players for the console game; `:bot` makes a computer player |
| `--seed 42` | fixed random seed: the same dice and cards every time (useful for the demo) |
| `--max-rounds 30` | stop after 30 rounds; the richest player (net worth) wins |
| `--bot-delay 300` | pause of computer players in the window, in milliseconds (default 700) |
| `--help` | show the help |

Examples:

```sh
java -jar dist/monopoly.jar --players "Ivan:bot,Nolan:bot,Marwane:bot,Jeremy:bot" --seed 8
java -jar dist/monopoly.jar --gui --seed 42
```

## How to play

**Graphical window.** A setup window asks for 2 to 8 players (name, token,
computer or human). On your turn the buttons on the right become active:
*Roll dice*, then *Buy* or *Auction it* when you land on a free property,
then *Manage properties* (build, sell, mortgage, unmortgage),
*Propose trade* and *End turn* (*Roll again* after a double).
Bids, jail choices and trade answers open small dialogs. Computer players
wait a moment before each action so that their moves can be followed on the board.

**Console.** The same actions are offered as numbered menus.

### Rules implemented

- 40-square standard board, 2 to 8 players, $1,500 start money, turn order by dice
- doubles: roll again; the third double in a row sends the player to jail
- $200 salary when passing or landing on GO
- buying properties, or an auction when the player does not buy
- rent: streets (doubled for a full colour group, houses, hotel), train stations (25/50/100/200), utilities (4× or 10× the dice)
- Income Tax and Luxury Tax, 16 Chance and 16 Community Chest cards
- jail: pay $50 bail, use a Get Out of Jail Free card or roll a double; after three failed attempts the bail must be paid
- building houses and hotels evenly, bank stock of 32 houses and 12 hotels
- selling buildings, mortgaging (half price) and unmortgaging (+10 %)
- trades of properties, money and jail cards between players
- raising money automatically before bankruptcy; bankruptcy gives all assets to the creditor
- the last player left wins (or the richest one when a round limit is set)

## Project structure

```
src/main/java/lu/uni/modelling/monopoly/
├── Main.java                 entry point, command line options
├── game/                     MonopolyGame, Turn, Dice, Bank, Auction, Trade, GameState, TradeStatus
├── player/                   Player, GamePiece, TokenType
├── board/                    Board, ColorGroup, ColorType, BoardFactory
│   ├── square/               Square, ActionSquare, OwnableSquare, StreetProperty, TrainStation,
│   │                         Utility, GoSquare, JailSquare, GoToJailSquare, FreeParkingSquare,
│   │                         TaxSquare, CardSquare
│   └── upgrade/              Upgrade, UpgradeType
├── card/                     CardDeck, Card and its 7 subclasses, DeckType, CardFactory
├── control/                  PlayerController, GameListener, BotController, JailChoice
├── cli/                      console view and console controller
└── gui/                      Swing window: MonopolyFrame, GuiLauncher, GuiController, UserAction
    ├── view/                 BoardPanel, SidePanel, GameSnapshot, Theme
    └── dialog/               SetupDialog, ManageDialog, TradeDialog
src/test/java/lu/uni/modelling/monopoly/   JUnit 5 tests
```

Fixed values such as the rules (GO salary, bail, prices of stations and
utilities), texts of the user interface and animation timings are named
constants at the top of the class that uses them.

The packages `game`, `player`, `board` and `card` hold the classes of the class
diagram. `control`, `cli` and `gui` are the user interface layer, which is
not part of the domain model.

## Tests

```sh
mvn test
```

30 JUnit tests cover movement and GO salary, doubles and jail, rent rules,
even building and hotels, mortgages, auctions, trades, raising money,
bankruptcy, and ten complete games between computer players that must end
with a winner.

## Design and implementation

| Diagram | Where it shows in the code |
|---|---|
| Class diagram | one Java class per class, same attributes and operations (`game`, `player`, `board`, `card`) |
| Use case diagram | each use case is a method or a controller action (e.g. *Buy Property* → `Player.buyProperty`, *Start an Auction* → `MonopolyGame.startAuction`) |
| Sequence diagram (UC-03 Take Turn) | `MonopolyGame.playTurn` → `Turn.rollAndMove` → `Dice.roll` → `Board.getNextIndex` → `Player.moveTo` → `Square.onLand` |
| Activity diagram (main game play) | the loop in `MonopolyGame.playTurn`: jail check, roll, move, square effect, manage/trade, double check |

### Changes compared with the design

- **`GoToJailSquare`** was missing from the class diagram, although the sequence diagram uses it. We added it as a subclass of `ActionSquare`.
- **`PlayerController` and `GameListener`** were added. The model asks a controller for each decision (buy, bid, jail, manage, trade) and reports events to listeners. Thanks to this, the same model works with the console, the Swing window and the bots.
- **`Player` knows its `MonopolyGame`** to reach the bank and the board (for example in `buyProperty` and `goToJail`). The class diagram did not show this association.
- **The `Bank` stores `Upgrade` objects** in two lists instead of two counters, so that the `{xor}` constraint (an upgrade is in the bank or on one street) holds in the code.
- **`StreetProperty.rents`** has 6 values (base rent, 1–4 houses, hotel) instead of 7.
- **Raising money** before a bankruptcy is automatic (sell buildings, then mortgage) instead of an interactive menu.
- **Factories** (`BoardFactory`, `CardFactory`) create the 40 squares and the 32 cards.
- Small signature changes: `addPlayer` also takes the controller, `endGame` takes the winner, `onPass` and `release` take the game.
- Fixed values that the class diagram shows as attributes with a default (`salary = 200`, `bail = 50`, `maxTurnsInJail = 3`, `size = 40`, `baseRent = 25`) are `static final` constants (`GoSquare.SALARY`, `JailSquare.BAIL`, …), read through the same getters.

## Documentation

`docs/diagrams/` holds the activity diagram, the UC-03 Take Turn sequence
diagram (PDF and draw.io source) and the use case specifications.
`docs/DEMO_SCRIPT.md` describes the recorded demo game (seed 79).

## Use of AI

AI assistance was used during the implementation, as allowed by the project
instructions. All team members reviewed the code and can explain it.
