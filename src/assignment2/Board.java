//Name: Abeer Abu Shiekah
//ID: 1097512

package assignment2;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

public class Board {
   private CircularDoublyLinkedList<Square> squares = new CircularDoublyLinkedList<>();
   private Node<Square> goNode;
   private Node<Square> jailNode;
   private ArrayList<String> expansions = new ArrayList<>();
   
   //Getters
   public Node<Square> getGoNode() {
       return goNode;
   }
   
   public Node<Square> getJailNode() {
       return jailNode;
   }
   
   public int size() {
       return squares.size();
   }
   
   //Reading board file
   public void loadFromFile(String fileName) throws FileNotFoundException {
     Scanner input = new Scanner(new File(fileName));
     
     while(input.hasNextLine()) {
       String line = input.nextLine().trim();
       
       String[] parts = line.split("\\|");
       if(parts[0].equals("EXPAND")) {
           expansions.add(line);
           continue;
       }
       
       Square square = createSquare(parts, 0);
       squares.addLast(square);
       Node<Square> newNode = squares.getHead().prev;
       
         switch (parts[0]) {
             case "GO":
                 goNode = newNode;
                 break;
             case "JAIL":
                 jailNode = newNode;
                 break;
             default:
                 break;
         }
    } 
     input.close();
   }
   
   //Creating squares from the board text file based on their property type
   private Square createSquare(String[] f, int start) {
        String type = f[start].trim();
        String name = f[start + 1].trim();
        switch (type) {
            case "PROPERTY":
                return new PropertySquare(name, f[start + 2].trim(),
                        Integer.parseInt(f[start + 3].trim()), Integer.parseInt(f[start + 4].trim()));
            case "TRANSIT":
                return new TransitSquare(name, Integer.parseInt(f[start + 2].trim()));
            case "TAX":
                return new TaxSquare(name, Integer.parseInt(f[start + 2].trim()));
            case "CHANCE":
            case "COMMUNITY":
                return new CardSquare(name, type);
            case "GO":
            case "JAIL":
            case "FREE":
            case "GO_TO_JAIL":
                return new CornerSquare(name, type);
            default:
                throw new IllegalArgumentException("Unknown square type in board file: " + type);
        }
    }
   
   //Basic moving from position to position
   public Node<Square> step(Node<Square> current, int steps, Player p) {
       if(steps == 0) {
           return current;
       }
       else if (steps <0) {
           return step(current.prev, steps + 1, p); 
       }
       else if(current.next == goNode) {
           p.addCash(200); 
       }
       return step(current.next, steps - 1, p);  
    }
   
   //Returns true if p owns every PROPERTY of this color (rent doubles)
   boolean ownsGroup(Node<Square> current, Node<Square> start, String color, Player p) {
       if(current.data instanceof PropertySquare property) {
           if (property.getColor().equals(color) && property.getOwner() != p) {
                return false;
            }
       }
       if(current.next == start) {
           return true;
       }
       return ownsGroup(current.next, start, color, p);
   }
   
   //Searching through board to find square based on name
   Node<Square> findByName(Node<Square> current, String name, int remaining) {
       if(remaining == 0)
           return null;
       else if (current.data.getName().equals(name)) {
           return current;
       }
       else {
           return findByName(current.next, name, remaining - 1);
       }
   }
   
   //Searching through board to find square based on type and nearest to position
   Node<Square> findNearest(Node<Square> current, String type, int remaining) {
       if(remaining == 0)
           return null;
       else if (current.data.getType().equals(type)) {
           return current;
       }
       else {
           return findNearest(current.next, type, remaining - 1);
       }
   }

   //Twist 3: at the end of turn 20, insert each EXPAND square after its named square   
   public void applyExpansions() {
       for (String line : expansions) {
            String[] parts = line.split("\\|");
            Square newSquare = createSquare(parts, 2);
            String afterSquare = parts[1].trim();
            Node<Square> previousSquare = findByName(goNode, afterSquare, squares.size());
            squares.insertAfter(previousSquare, newSquare);
            System.out.println("EXPAND|" + newSquare.getName() + "|" + afterSquare);
       }
   }
   
}
