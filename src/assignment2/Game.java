//Name: Qmasha Almansoori
//ID: 1099816

package assignment2;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

public class Game {
    private ArrayList<Player> allPlayers = new ArrayList<>();
    private ArrayList<Player> bankruptPlayers = new ArrayList<>();
    private LinkedQueue<Player> turnQueue = new LinkedQueue<>();
    private LinkedQueue<Card> chanceCards = new LinkedQueue<>();
    private LinkedQueue<Card> communityCards = new LinkedQueue<>();
    private int turnCount;
    private int maxTurns;
    private Board board = new Board();
    private Dice dice = new Dice();
    private GameLogger logger = new GameLogger();
    private Scanner keyboard = new Scanner(System.in);

    public Game() {
        this(60);
    }

    public Game(int maxTurns) {
        this.maxTurns = maxTurns;
    }

    public Board getBoard() {
        return board;
    }

    public GameLogger getLogger() {
        return logger;
    }

    public void addPlayer(Player player) {
        allPlayers.add(player);
        turnQueue.enqueue(player);
    }

    public void loadCards(String fileName) throws FileNotFoundException {
        ArrayList<Card> chanceList = new ArrayList<>();
        ArrayList<Card> communityList = new ArrayList<>();
        Scanner input = new Scanner(new File(fileName));
        while (input.hasNextLine()) {
            String line = input.nextLine().trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] f = line.split("\\|", -1);
            Card card = new Card(f[0].trim(), f[1].trim(), f[2].trim(), f[3].trim(), f[4].trim());
            if (card.getDeck().equals("CHANCE")) {
                chanceList.add(card);
            } else {
                communityList.add(card);
            }
        }
        input.close();
        Collections.shuffle(chanceList);
        Collections.shuffle(communityList);
        for (Card card : chanceList) {
            chanceCards.enqueue(card);
        }
        for (Card card : communityList) {
            communityCards.enqueue(card);
        }
    }

    public void play() {
        while (!isGameOver()) {
            turnCount++;
            Player player = turnQueue.dequeue();
            logger.log("TURN|" + turnCount + "|" + player.getName());
            takeTurn(player, 0);
            if (!player.isBankrupt()) {
                turnQueue.enqueue(player);
            }
            if (turnCount == 20) {
                board.applyExpansions();
            }
        }
        logger.log("END|" + (activeCount() <= 1 ? "LAST_PLAYER" : "MAX_TURNS"));
        printRanking();
    }

    public boolean isGameOver() {
        return activeCount() <= 1 || turnCount >= maxTurns;
    }

    private int activeCount() {
        return allPlayers.size() - bankruptPlayers.size();
    }

    public void takeTurn(Player player, int doublesCount) { 
        System.out.println("-----------------------------------------------------------");
        System.out.printf("Player %s's turn%n%n", player.getName());
        if (player.isBankrupt()) {
            return;
        }
        if (doublesCount == 0 && player.isInJail()) {
            playJailTurn(player);
            return;
        }
        dice.roll();
        logger.log("ROLL|" + player.getName() + "|" + dice.getDie1() + "|" + dice.getDie2());
        boolean isDouble = dice.isDouble();
        if (isDouble && doublesCount == 2) {
            sendToJail(player);
            return;
        }
        movePlayer(player, dice.getTotal());
        landOn(player);
        if (isDouble && !player.isInJail() && !player.isBankrupt()) {
            takeTurn(player, doublesCount + 1);
        }
    }

    public void playJailTurn(Player player) {
        Card card = player.useJailFreeCard();
        if (card != null) {
            deckOf(card.getDeck()).enqueue(card);
            player.setInJail(false);
            player.resetJailAttempts();
            logger.log("JAIL_FREE|" + player.getName());
            takeTurn(player, 0);
            return;
        }
        dice.roll();
        String rolled = player.getName() + "|" + dice.getDie1() + "|" + dice.getDie2();
        if (dice.isDouble()) {
            logger.log("JAIL_ROLL|" + rolled + "|RELEASED");
            leaveJail(player);
            movePlayer(player, dice.getTotal());
            landOn(player);
        } else if (player.incrementJailAttempts() < 3) {
            logger.log("JAIL_ROLL|" + rolled + "|STAY");
        } else {
            logger.log("JAIL_ROLL|" + rolled + "|FINE");
            leaveJail(player);
            charge(player, null, 50, "CASH");
            if (!player.isBankrupt()) {
                movePlayer(player, dice.getTotal());
                landOn(player);
            }
        }
    }

    private void leaveJail(Player player) {
        player.setInJail(false);
        player.resetJailAttempts();
    }

    public void landOn(Player player) {
        if (player.isBankrupt() || player.isInJail()) {
            return;
        }
        player.getPosition().data.land(this, player);
    }

    public void movePlayer(Player player, int steps) {
        Node<Square> from = player.getPosition();
        int cashBefore = player.getCash();
        Node<Square> to = board.step(from, steps, player);
        player.setPosition(to);
        logger.log("MOVE|" + player.getName() + "|" + from.data.getName() + "|" + to.data.getName());
        if (player.getCash() > cashBefore) {
            logger.log("SALARY|" + player.getName() + "|" + player.getCash());
        }
    }

    public void sendToJail(Player player) {
        player.setPosition(board.getJailNode());
        player.setInJail(true);
        player.resetJailAttempts();
        logger.log("JAIL|" + player.getName());
    }

    public void offerPurchase(Player player, Square square) {
        int price = square.getPrice();
        if (player.getCash() < price) {
            return;
        }
        System.out.printf("%s, buy %s for %d? You have AED %d%n", player.getName(), square.getName(), price, player.getCash());
        System.out.println("Type Y for yes and N for no");
        System.out.print("Answer: ");
        char choice = keyboard.next().toUpperCase().charAt(0);
        if (choice == 'Y') {
            player.addCash(-price);
            player.addOwned(square);
            square.setOwner(player);
            logger.log("BUY|" + player.getName() + "|" + square.getName() + "|" + player.getCash());
        } else if (choice != 'N') {
            offerPurchase(player, square);
        }
    }

    public boolean pay(Player payer, Player creditor, int amount) {
        int actual = Math.min(amount, payer.getCash());
        payer.addCash(-actual);
        if (creditor != null) {
            creditor.addCash(actual);
        }
        return actual == amount;
    }

    public void payRent(Player payer, Player owner, int rent) {
        charge(payer, owner, rent, "RENT");
    }

    public void payTax(Player player, int amount) {
        charge(player, null, amount, "TAX");
    }

    private void charge(Player payer, Player creditor, int amount, String kind) {
        int actual = Math.min(amount, payer.getCash());
        boolean paid = pay(payer, creditor, amount);
        if (kind.equals("RENT")) {
            logger.log("RENT|" + payer.getName() + "|" + creditor.getName() + "|" + actual + "|"
                    + payer.getCash() + "|" + creditor.getCash());
        } else if (kind.equals("TAX")) {
            logger.log("TAX|" + payer.getName() + "|" + actual + "|" + payer.getCash());
        } else {
            logCash(payer, -actual);
        }
        if (!paid) {
            bankrupt(payer, creditor);
        }
    }

    private void logCash(Player player, int change) {
        String sign = change > 0 ? "+" : "";
        logger.log("CASH|" + player.getName() + "|" + sign + change + "|" + player.getCash());
    }

    public void payEach(Player player, int amount) {
        eachStep(player, amount, turnQueue.size(), true);
    }

    public void collectEach(Player player, int amount) {
        eachStep(player, amount, turnQueue.size(), false);
    }

    private void eachStep(Player player, int amount, int remaining, boolean playerPays) {
        if (remaining == 0) {
            return;
        }
        Player other = turnQueue.dequeue();
        if (!playerPays) {
            transfer(other, player, amount);
        } else if (!player.isBankrupt()) {
            transfer(player, other, amount);
        }
        if (!other.isBankrupt()) {
            turnQueue.enqueue(other);
        }
        eachStep(player, amount, remaining - 1, playerPays);
    }

    private void transfer(Player payer, Player receiver, int amount) {
        int actual = Math.min(amount, payer.getCash());
        boolean paid = pay(payer, receiver, amount);
        logCash(payer, -actual);
        logCash(receiver, actual);
        if (!paid) {
            bankrupt(payer, receiver);
        }
    }

    public void bankrupt(Player player, Player creditor) {
        player.setBankrupt(true);
        bankruptPlayers.add(player);
        returnSquares(player.getOwned(), 0);
        player.clearOwned();
        returnJailFreeCards(player);
        removeFromQueue(player, turnQueue.size());
        logger.log("BANKRUPT|" + player.getName() + "|" + (creditor == null ? "BANK" : creditor.getName()));
    }

    private void returnSquares(ArrayList<Square> owned, int index) {
        if (index == owned.size()) {
            return;
        }
        owned.get(index).setOwner(null);
        returnSquares(owned, index + 1);
    }

    private void returnJailFreeCards(Player player) {
        Card card = player.useJailFreeCard();
        if (card == null) {
            return;
        }
        deckOf(card.getDeck()).enqueue(card);
        returnJailFreeCards(player);
    }

    private void removeFromQueue(Player player, int remaining) {
        if (remaining == 0) {
            return;
        }
        Player front = turnQueue.dequeue();
        if (front != player) {
            turnQueue.enqueue(front);
        }
        removeFromQueue(player, remaining - 1);
    }

    private LinkedQueue<Card> deckOf(String deck) {
        return deck.equals("CHANCE") ? chanceCards : communityCards;
    }

    public void drawCard(Player player, String deck) {
        LinkedQueue<Card> cards = deckOf(deck);
        if (cards.isEmpty()) {
            return;
        }
        Card card = cards.dequeue();
        logger.log("CARD|" + player.getName() + "|" + card.getID());
        applyCard(player, card);
    }

    public void applyCard(Player player, Card card) {
        LinkedQueue<Card> deck = deckOf(card.getDeck());
        String argument = card.getArgument();
        boolean landAfter = false;

        switch (card.getEffect()) {
            case "MOVE_TO":
                landAfter = moveForwardTo(player, board.findByName(player.getPosition().next, argument, board.size()));
                break;
            case "MOVE_BY":
                movePlayer(player, Integer.parseInt(argument));
                landAfter = true;
                break;
            case "NEAREST":
                landAfter = moveForwardTo(player, board.findNearest(player.getPosition().next, argument, board.size()));
                break;
            case "COLLECT":
                player.addCash(Integer.parseInt(argument));
                logCash(player, Integer.parseInt(argument));
                break;
            case "PAY":
                charge(player, null, Integer.parseInt(argument), "CASH");
                break;
            case "PAY_EACH":
                payEach(player, Integer.parseInt(argument));
                break;
            case "COLLECT_EACH":
                collectEach(player, Integer.parseInt(argument));
                break;
            case "GO_TO_JAIL":
                sendToJail(player);
                break;
            case "JAIL_FREE":
                player.addJailFreeCard(card);
                return;
            case "REVERSE":
                logger.log("REVERSE|" + player.getName());
                reverse(turnQueue);
                logger.log("ORDER" + queueOrder(turnQueue.size()));
                break;
            case "RECALL":
                recall(deck);
                break;
            default:
                break;
        }
        deck.enqueue(card);
        if (landAfter) {
            landOn(player);
        }
    }

    private boolean moveForwardTo(Player player, Node<Square> target) {
        if (target == null) {
            return false;
        }
        movePlayer(player, forwardDistance(player.getPosition(), target));
        return true;
    }

    private int forwardDistance(Node<Square> current, Node<Square> target) {
        if (current.next == target) {
            return 1;
        }
        return 1 + forwardDistance(current.next, target);
    }

    private void recall(LinkedQueue<Card> deck) {
        int size = deck.size();
        if (size <= 3) {
            return;
        }
        rotate(deck, size - 3);
        Card first = deck.dequeue();
        Card second = deck.dequeue();
        Card third = deck.dequeue();
        logger.log("RECALL|" + first.getDeck() + "|" + first.getID() + "|" + second.getID() + "|" + third.getID());
        deck.enqueue(first);
        deck.enqueue(second);
        deck.enqueue(third);
        rotate(deck, size - 3);
    }

    private String queueOrder(int remaining) {
        if (remaining == 0) {
            return "";
        }
        Player player = turnQueue.dequeue();
        turnQueue.enqueue(player);
        return "|" + player.getName() + queueOrder(remaining - 1);
    }

    public static <T> void reverse(LinkedQueue<T> queue) {
        if (queue.isEmpty()) {
            return;
        }
        T front = queue.dequeue();
        reverse(queue);
        queue.enqueue(front);
    }

    public static <T> void rotate(LinkedQueue<T> queue, int k) {
        if (k <= 0) {
            return;
        }
        queue.enqueue(queue.dequeue());
        rotate(queue, k - 1);
    }

    public void printRanking() {
        System.out.println();
        System.out.println("-----------Ranking Leaderboard-----------");
        ArrayList<Player> remaining = new ArrayList<>();
        for (Player player : allPlayers) {
            if (!player.isBankrupt()) {
                remaining.add(player);
            }
        }
        int position = 1;
        while (!remaining.isEmpty()) {
            int best = 0;
            for (int i = 1; i < remaining.size(); i++) {
                if (remaining.get(i).getNetWorth() > remaining.get(best).getNetWorth()) {
                    best = i;
                }
            }
            Player player = remaining.remove(best);
            logger.log("RANK|" + position + "|" + player.getName() + "|" + player.getNetWorth());
            position++;
        }
        for (int i = bankruptPlayers.size() - 1; i >= 0; i--) {
            logger.log("RANK|" + position + "|" + bankruptPlayers.get(i).getName() + "|0");
            position++;
        }
    }
}
