package lu.uni.modelling.monopoly.board.square;

import lu.uni.modelling.monopoly.card.Card;
import lu.uni.modelling.monopoly.card.CardDeck;
import lu.uni.modelling.monopoly.card.GetOutOfJailCard;
import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public class CardSquare extends ActionSquare {

    private final CardDeck deck;

    public CardSquare(int index, CardDeck deck) {
        super(index, deck.getType().getLabel(), "Draw a " + deck.getType().getLabel() + " card");
        this.deck = deck;
    }

    @Override
    protected void performAction(Player player, MonopolyGame game) {
        Card card = this.deck.draw();
        game.log(player.getName() + " draws " + this.getName() + ": \"" + card.getDescription() + "\"");
        card.apply(player, game);

        if (!(card instanceof GetOutOfJailCard)) {
            this.deck.putBack(card);
        }
    }

    public CardDeck getDeck() {
        return this.deck;
    }
}
