//Name: Qmasha Almansoori
//ID: 1099816

package assignment2;

public abstract class Square {
    private String name;
    private String type;

    public Square(String name, String type) {
        this.name = name;
        this.type = type;
    }

    public String getName() { return name; }
    public String getType() { return type; }
    public int getPrice() { return 0; }
    public void setOwner(Player owner) { }

    public abstract void land(Game game, Player player);
}
