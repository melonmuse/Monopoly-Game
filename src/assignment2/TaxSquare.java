//Name: Qmasha Almansoori
//ID: 1099816

package assignment2;

public class TaxSquare extends Square {
    private int amount;

    public TaxSquare(String name, int amount) {
        super(name, "TAX");
        this.amount = amount;
    }

    public int getAmount() { return amount; }

    @Override
    public void land(Game game, Player player) {
        game.payTax(player, amount);
    }
}

