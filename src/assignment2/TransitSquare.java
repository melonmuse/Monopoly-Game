//Name: Qmasha Almansoori
//ID: 1099816

package assignment2;

import java.util.ArrayList;

public class TransitSquare extends Square {
    private int price;
    private Player owner;

    public TransitSquare(String name, int price) {
        super(name, "TRANSIT");
        this.price = price;
    }

    @Override
    public int getPrice() { return price; }
    public Player getOwner() { return owner; }
    @Override
    public void setOwner(Player owner) { this.owner = owner; }
    public int transitRent(int owned) {
        if (owned <= 1) {
            return 25;
        }
        return 2 * transitRent(owned - 1);
    }
    private int countTransit(ArrayList<Square> list, int index) {
        if (index == list.size()) {
            return 0;
        }
        int here = (list.get(index) instanceof TransitSquare) ? 1 : 0;
        return here + countTransit(list, index + 1);
    }

    @Override
    public void land(Game game, Player player) {
        if (owner == null) {
            game.offerPurchase(player, this);
        } else if (owner != player) {
            int n = countTransit(owner.getOwned(), 0);
            game.payRent(player, owner, transitRent(n));
        }
    }
}
