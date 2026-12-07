package lu.uni.modelling.monopoly.card;

public final class CardFactory {

    private CardFactory() {
    }

    public static CardDeck createChance() {
        CardDeck deck = new CardDeck(DeckType.CHANCE);
        deck.add(new MoveToPlaceCard("Advance to GO. Collect $200.", 0));
        deck.add(new MoveToPlaceCard("Advance to Illinois Avenue.", 24));
        deck.add(new MoveToPlaceCard("Advance to St. Charles Place.", 11));
        deck.add(new MoveToPlaceCard("Take a walk on the Boardwalk.", 39));
        deck.add(new MoveToPlaceCard("Take a trip to Reading Railroad.", 5));
        deck.add(new FinancialCard("Bank pays you a dividend of $50.", 50));
        deck.add(new GetOutOfJailCard(deck));
        deck.add(new MoveStepsCard("Go back 3 spaces.", -3));
        deck.add(new GoToJailCard());
        deck.add(new RepairCard("Make general repairs: $25 per house, $100 per hotel.", 25, 100));
        deck.add(new FinancialCard("Speeding fine: pay $15.", -15));
        deck.add(new BirthdayCard("You have been elected chairman of the board. Pay each player $50.", -50));
        deck.add(new FinancialCard("Your building loan matures. Collect $150.", 150));
        deck.add(new FinancialCard("You won a crossword competition. Collect $100.", 100));
        deck.add(new FinancialCard("Pay poor tax of $15.", -15));
        deck.add(new MoveStepsCard("Advance 4 spaces.", 4));

        return deck;
    }

    public static CardDeck createCommunityChest() {
        CardDeck deck = new CardDeck(DeckType.COMMUNITY_CHEST);
        deck.add(new MoveToPlaceCard("Advance to GO. Collect $200.", 0));
        deck.add(new FinancialCard("Bank error in your favour. Collect $200.", 200));
        deck.add(new FinancialCard("Doctor's fee. Pay $50.", -50));
        deck.add(new FinancialCard("From sale of stock you get $50.", 50));
        deck.add(new GetOutOfJailCard(deck));
        deck.add(new GoToJailCard());
        deck.add(new FinancialCard("Holiday fund matures. Receive $100.", 100));
        deck.add(new FinancialCard("Income tax refund. Collect $20.", 20));
        deck.add(new BirthdayCard("It is your birthday. Collect $10 from every player.", 10));
        deck.add(new FinancialCard("Life insurance matures. Collect $100.", 100));
        deck.add(new FinancialCard("Pay hospital fees of $100.", -100));
        deck.add(new FinancialCard("Pay school fees of $50.", -50));
        deck.add(new FinancialCard("Receive $25 consultancy fee.", 25));
        deck.add(new RepairCard("You are assessed for street repairs: $40 per house, $115 per hotel.", 40, 115));
        deck.add(new FinancialCard("You have won second prize in a beauty contest. Collect $10.", 10));
        deck.add(new FinancialCard("You inherit $100.", 100));

        return deck;
    }
}
