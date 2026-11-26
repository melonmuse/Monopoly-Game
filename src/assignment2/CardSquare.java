//Name: Qmasha Almansoori
//ID: 1099816

package assignment2;

public class CardSquare extends Square {
    private String deck;

    public CardSquare(String name, String deck) {
        super(name, deck);
        this.deck = deck;
    }

    public String getDeck() { return deck; }

    @Override
    public void land(Game game, Player player) {
        game.drawCard(player, deck);
    }
}
