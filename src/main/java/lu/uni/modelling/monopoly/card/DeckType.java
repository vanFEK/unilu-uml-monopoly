package lu.uni.modelling.monopoly.card;

public enum DeckType {
    COMMUNITY_CHEST("Community Chest"),
    CHANCE("Chance");

    private final String label;

    DeckType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return this.label;
    }
}
