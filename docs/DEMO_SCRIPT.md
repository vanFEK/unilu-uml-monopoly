# Demo video script (2–3 minutes)

The game uses a fixed seed, so the dice and cards are the same every time.
With seed 79 the first turns show rent, a double, buying, jail and houses
within about one minute.

## Start

```sh
java -jar dist/monopoly.jar --gui --seed 79 --bot-delay 300
```

In the setup window keep the default players and press **OK**:

| Player | Token | Type |
|---|---|---|
| Ivan | Top hat | human (you click) |
| Nolan | Race car | computer |
| Marwane | Battleship | computer |
| Jeremy | Thimble | computer |

The dice decide the order: **Jeremy → Marwane → Nolan → Ivan**.

## Rules for Ivan's clicks

Click like this the whole time, so the game is the same as when we planned it:

- free property and enough money → **Buy**
- auction dialog → **Cancel** (or 0)
- in jail: with $400 or more → **Pay $50 bail**, otherwise **Roll for a double**
- trade offer → **No**
- after each roll → **End turn** (or **Roll again** after a double)

## Scenes

| Time | What happens | What to show or say |
|---|---|---|
| 0:00 | Setup window, press OK | "2 to 8 players, each human or computer" |
| 0:10 | Jeremy, Marwane and Nolan play automatically | bots act, the log on the right follows |
| 0:20 | **Ivan, turn 1:** Roll → 5 + 3 → Vermont Avenue (Nolan's) | rent of $6 is paid automatically |
| 0:35 | **Ivan, turn 2:** Roll → 2 + 2 double → Electric Company → **Buy** → **Roll again** → 5 + 2 → New York Avenue → **Buy** | a double gives another roll (loop of the sequence diagram) |
| 0:55 | Jeremy lands on New York Avenue | Jeremy pays $16 rent to Ivan |
| 1:05 | Marwane rolls two doubles, buys Park Place and Boardwalk, builds a house | houses on the colour bar, owner frame in his colour |
| 1:20 | **Ivan, turn 3:** Roll → 5 + 6 → Go To Jail | token goes to jail, the "IN JAIL" badge appears |
| 1:30 | **Ivan, turn 4:** jail dialog → **Pay $50 bail** → 6 + 2 → Tennessee Avenue → **Buy** | the three ways out of jail |
| 1:45 | Nolan buys Baltic Avenue from Jeremy in a trade and builds on the brown streets | trade line in the log, green houses |
| 1:55 | **Manage properties** once, then close it | build / sell / mortgage dialog |
| — | cut: keep playing with the rules above (about 5 minutes, not in the video) | — |
| 2:10 | Jeremy declares bankruptcy, later Ivan and Nolan | bankruptcy line in the log, assets go to Marwane |
| 2:25 | "Marwane wins the game!" dialog with the standings | end of the game |

Optional, 15 seconds: the console version.

```sh
java -jar dist/monopoly.jar --players "Ivan:bot,Nolan:bot,Marwane:bot,Jeremy:bot" --seed 8
```

## Recording

- Windows: Win + Alt + R (Xbox Game Bar). macOS: Cmd + Shift + 5. Or OBS Studio.
- Full HD, the game window maximised.
- Cut the long middle part; keep the video under 3 minutes for a 15-minute talk.
- Export as MP4 and add it to the submission ZIP.
