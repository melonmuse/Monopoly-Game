//Name: Abeer Abu Shiekah
//ID: 1097512

package assignment2;
import java.util.ArrayList;

public class Player {
    private String name;
    private int cash;
    private Node<Square> position;
    private ArrayList<Square> owned = new ArrayList<>();
    private int jailAttempts;
    private ArrayList<Card> jailFreeCards = new ArrayList<>();
    private boolean inJail;
    private boolean bankrupt;
    
    public Player(String name, Node<Square> startPosition) {
        this.name = name;
        this.cash = 1500;
        this.position = startPosition;
    }
    
    public String getName() {
        return name;
    }

    public int getCash() {
        return cash;
    }

    public Node<Square> getPosition() {
        return position;
    }
    
    public void setPosition(Node<Square> position) {
        this.position = position;
    }
    
    public ArrayList<Square> getOwned() {
        return owned;
    }
    
    public void addOwned(Square square) {
        owned.add(square);
    }
    
    public void clearOwned() {
        owned.clear();
    }
    
    public void addCash(int amount) {
        cash = cash + amount;
    }
    
    public int netWorth(ArrayList<Square> owned, int index) {
        if(index == owned.size()) {
            return 0;
        }
        return owned.get(index).getPrice() + netWorth(owned, index+1);
    }
    
    public int getNetWorth() {
        return cash + netWorth(owned, 0);
    }
    
    public boolean isInJail() {
        return inJail;
    }
    
    public ArrayList<Card> getJailFreeCards() {
        return jailFreeCards;
    }
    
    public void setInJail(boolean inJail) {
        this.inJail=inJail;
    }
    
    public int incrementJailAttempts() {
        jailAttempts++;
        return jailAttempts;
    }
    
    public void resetJailAttempts() {
        jailAttempts = 0;
    }
    
    public void addJailFreeCard(Card card) {
        jailFreeCards.add(card);
    }
    
    public Card useJailFreeCard() {
        if(jailFreeCards.isEmpty()) 
            return null;
        Card firstCard = jailFreeCards.getFirst();
        jailFreeCards.remove(firstCard);
        return firstCard;
    }

    public boolean isBankrupt() {
        return bankrupt;
    }

    public void setBankrupt(boolean bankrupt) {
        this.bankrupt = bankrupt;
    }
}
