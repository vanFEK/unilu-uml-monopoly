package lu.uni.modelling.monopoly.card;

import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public class GetOutOfJailCard extends Card {

    private final CardDeck origin;

    public GetOutOfJailCard(CardDeck origin) {
        super("Get out of jail free. This card may be kept until needed.");
        this.origin = origin;
    }

    @Override
    public void apply(Player player, MonopolyGame game) {
        player.addJailCard(this);
        game.log(player.getName() + " keeps the Get Out of Jail Free card.");
    }

    public CardDeck getOrigin() {
        return this.origin;
    }
}
