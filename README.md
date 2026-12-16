# Tien Len (Tiến Lên)

A Vietnamese climbing card game for Android, built with Java in Android Studio.
Play against 3 computer opponents. Each player gets 13 cards; the holder of the
3♠ leads, and the first player to shed every card wins the round.

## Opening the project

1. Open Android Studio → **File → Open** → select this folder.
2. Let Gradle sync (the wrapper is included).
3. Run the `app` configuration on an emulator or device (minSdk 24, targetSdk 34).

## Rules implemented

- Standard 52-card deck, 4 players, 13 cards each.
- Cards rank 3 (low) → 2 (high); equal ranks are ordered ♠ < ♣ < ♦ < ♥.
- Combinations: singles, pairs, triples, four-of-a-kind, runs of 3+
  consecutive ranks (no 2s), and consecutive-pair runs of 3+ pairs (no 2s).
- A play must match the type on the table (runs must match length), except:
  - a four-of-a-kind chops a single 2 or a pair of 2s,
  - 3 consecutive pairs chop a single 2 or a pair of 2s,
  - 4 consecutive pairs chop a single 2, a pair of 2s, a triple of 2s,
    a four-of-a-kind, and 3 consecutive pairs.
- The round's first play must include the 3♠.
- When everyone else passes, the last player to play leads a new trick with
  anything. First player with no cards wins.

## Project layout

- `app/src/main/java/com/harryscamander/tienlen/model/` — cards and combinations
- `app/src/main/java/com/harryscamander/tienlen/game/` — rules engine and game loop
- `app/src/main/java/com/harryscamander/tienlen/ai/` — bot opponents
- `app/src/main/java/com/harryscamander/tienlen/` — activity and card UI
- `app/src/test/` — JUnit tests for the rules engine
