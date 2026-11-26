//Name: Qmasha Almansoori
//ID: 1099816

package assignment2;

import java.io.FileNotFoundException;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        String boardFile = args.length > 0 ? args[0] : "board_file.txt";
        String cardFile = args.length > 1 ? args[1] : "card_file.txt";

        ArrayList<String> names = new ArrayList<>();
        for (int i = 2; i < args.length; i++) {
            names.add(args[i]);
        }
        if (names.size() < 2) {
            names.clear();
            names.add("Ali");
            names.add("Omar");
            names.add("Sara");
        }
        if (names.size() > 6) {
            System.out.println("A game has 2 to 6 players.");
            return;
        }

        Game game = new Game();
        try {
            game.getBoard().loadFromFile(boardFile);
            game.loadCards(cardFile);
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + e.getMessage());
            return;
        }

        for (String name : names) {
            game.addPlayer(new Player(name, game.getBoard().getGoNode()));
        }
        game.play();
    }
}
