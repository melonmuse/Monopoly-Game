//Name: Abeer Abu Shiekah
//ID: 1097512

package assignment2;
public class Card {
    private String id;
    private String text;
    private String effect;
    private String argument;
    private String deck;
    
    public Card(String deck, String id, String text, String effect, String argument) {
        this.deck = deck;
        this.id = id;
        this.text = text;
        this.effect = effect;
        this.argument = argument;
    }   
    
    public String getID(){return id;}
    public String getText(){return text;}
    public String getEffect(){return effect;}
    public String getArgument(){return argument;}
    public String getDeck(){return deck;}
}
