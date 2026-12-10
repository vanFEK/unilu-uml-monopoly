package lu.uni.modelling.monopoly.cli;

public class InputClosedException extends RuntimeException {

    private static final String MESSAGE = "The input was closed.";

    public InputClosedException() {
        super(MESSAGE);
    }
}
