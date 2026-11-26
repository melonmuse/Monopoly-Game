# Abu Dhabi Monopoly

**A console version of Monopoly set in Abu Dhabi, built on hand-written linked data structures and recursive game logic.**

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white)
![Data Structures](https://img.shields.io/badge/Data%20Structures-Linked%20Lists%20%26%20Queues-blue)
![Course](https://img.shields.io/badge/CSC301-Data%20Structures-lightgrey)



## Overview
Monopoly maps naturally onto linked data structures. The board loops forever, the turn order keeps cycling, and a drawn card goes to the bottom of its deck. For this data structures assignment, my partner and I built a playable Monopoly game for 2–6 players with Abu Dhabi landmarks (Corniche Road, Yas Island, Louvre Abu Dhabi, and the Metro lines). We implemented these structures ourselves instead of using `java.util` collections.

## Highlights
- **Circular, doubly linked board** loaded from a config file, so the board can be redesigned without changing any code.
- **Queue-based turn order and card decks.** Drawn cards go back to the bottom of the deck, and a "Reverse" card reverses the turn order recursively.
- **Full rule set:** buying properties, rent that doubles when the owner holds a whole colour group, Metro rent that doubles for each line owned, jail with three ways out, extra turns for doubles, and bankruptcy.
- **Board expansion:** after turn 20, new squares are inserted into the live linked list.
- **Structured event log** (`ROLL`, `MOVE`, `BUY`, `RENT`, `CARD`, `BANKRUPT`, …) and a final leaderboard ranked by net worth.

## My Role
I built the data-structure layer and the game's core models:
- `CircularDoublyLinkedList`, `Node`, and `LinkedQueue`, which are the generic structures the whole game runs on
- `Board`, which loads the board from a file, moves players (including paying the salary for passing GO), finds the nearest square of a type, and inserts expansion squares
- `Player`, `Card`, and `Dice`, including a recursive net-worth calculation

## Skills Demonstrated
- Implementing generic linked lists and queues from scratch
- Recursion used for game logic: reversing and rotating queues, counting owned Metro lines, calculating net worth, and settling payments between players
- OOP design with an abstract `Square` and polymorphic `land()` behaviour across six square types
- Parsing config files, with error handling for missing files

## Tech Stack
Java · NetBeans (Ant)

## Getting Started
**Prerequisites:** a Java Development Kit (JDK)

```bash
git clone https://github.com/melonmuse/Monopoly-Game.git
cd Monopoly-Game
javac -d out src/assignment2/*.java
java -cp out assignment2.Main board_file.txt card_file.txt Abeer Qmasha Sara
```
Pass between 2 and 6 player names. If you pass fewer than 2, the game starts with three default players. When you land on an unowned square you can afford, type `Y` to buy it or `N` to skip.

To change the board or the cards, edit `board_file.txt` and `card_file.txt`. Each line is a pipe-separated (`|`) record.

## Testing
- [ ] Start a game with 7 players. It should refuse to start.
- [ ] Check that owning a full colour group doubles the rent, and that Metro rent goes 25 → 50 → 100 AED.
- [ ] Draw the Reverse card. The `ORDER` log line should show the turn order reversed.
- [ ] After turn 20, an `EXPAND` line should appear and a new square should be on the board.
- [ ] Run the game with a missing board file. It should print an error message instead of crashing.

## Team
- **Abeer Abu Shiekah**: data structures, board, players, cards, dice
- **Qmasha Almansoori**: game engine, square behaviours, entry point
