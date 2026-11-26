//Name: Qmasha Almansoori
//ID: 1099816

package assignment2;

public class PropertySquare extends Square {
    private String color;
    private int price;
    private int rent;
    private Player owner;

    public PropertySquare(String name, String color, int price, int rent) {
        super(name, "PROPERTY");
        this.color = color;
        this.price = price;
        this.rent = rent;
    }

    public String getColor() { return color; }
    @Override
    public int getPrice() { return price; }
    public int getRent() { return rent; }
    public Player getOwner() { return owner; }
    @Override
    public void setOwner(Player owner) { this.owner = owner; }

    @Override
    public void land(Game game, Player player) {
        if (owner == null) {
            game.offerPurchase(player, this);
        } else if (owner != player) {
            Board board = game.getBoard();
            int amount = rent;
            if (board.ownsGroup(board.getGoNode(), board.getGoNode(), color, owner)) {
                amount = rent * 2;
            }
            game.payRent(player, owner, amount);
        }
    }
}
