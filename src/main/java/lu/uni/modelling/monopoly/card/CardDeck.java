package lu.uni.modelling.monopoly.card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

public class CardDeck {

    private final DeckType type;
    private final LinkedList<Card> cards = new LinkedList<>();

    public CardDeck(DeckType type) {
        this.type = type;
    }

    public void add(Card card) {
        this.cards.addLast(card);
    }

    public void shuffle(Random random) {
        List<Card> copy = new ArrayList<>(this.cards);
        Collections.shuffle(copy, random);
        this.cards.clear();
        this.cards.addAll(copy);
    }

    public Card draw() {
        return this.cards.removeFirst();
    }

    public void putBack(Card card) {
        this.cards.addLast(card);
    }

    public int size() {
        return this.cards.size();
    }

    public List<Card> getCards() {
        return List.copyOf(this.cards);
    }

    public DeckType getType() {
        return this.type;
    }
}
