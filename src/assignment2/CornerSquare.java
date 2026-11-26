//Name: Qmasha Almansoori
//ID: 1099816

package assignment2;

public class CornerSquare extends Square {
    private String kind;

    public CornerSquare(String name, String kind) {
        super(name, kind);
        this.kind = kind;
    }

    public String getKind() { return kind; }

    @Override
    public void land(Game game, Player player) {
        if (kind.equals("GO_TO_JAIL")) {
            game.sendToJail(player);
        }
    }
}