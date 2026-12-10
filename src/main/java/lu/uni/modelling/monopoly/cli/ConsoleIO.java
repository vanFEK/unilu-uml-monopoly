package lu.uni.modelling.monopoly.cli;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

public class ConsoleIO {

    private static final String YES_NO_SUFFIX = " (y/n): ";
    private static final String YES = "y";
    private static final String NO = "n";
    private static final String NOT_A_NUMBER = "Please enter a number.";
    private static final String OUT_OF_RANGE = "Please enter a number between %d and %d.";
    private static final String OPTION_FORMAT = "  %d) %s";
    private static final String CANCEL_OPTION = "  0) Cancel";
    private static final String INPUT_PROMPT = "> ";

    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleIO(InputStream in, PrintStream out) {
        this.scanner = new Scanner(in);
        this.out = out;
    }

    public void println(String text) {
        this.out.println(text);
    }

    public String ask(String prompt) {
        this.out.print(prompt);
        this.out.flush();

        if (!this.scanner.hasNextLine()) {
            throw new InputClosedException();
        }

        return this.scanner.nextLine().trim();
    }

    public boolean askYesNo(String prompt) {
        while (true) {
            String answer = this.ask(prompt + YES_NO_SUFFIX).toLowerCase();

            if (answer.startsWith(YES)) {
                return true;
            }

            if (answer.startsWith(NO)) {
                return false;
            }
        }
    }

    public int askInt(String prompt, int min, int max) {
        while (true) {
            String answer = this.ask(prompt);

            try {
                int value = Integer.parseInt(answer);

                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException exception) {
                this.println(NOT_A_NUMBER);
                continue;
            }

            this.println(String.format(OUT_OF_RANGE, min, max));
        }
    }

    public <T> T choose(String title, List<T> options) {
        this.println(title);

        for (int i = 0; i < options.size(); i++) {
            this.println(String.format(OPTION_FORMAT, i + 1, options.get(i)));
        }

        this.println(CANCEL_OPTION);
        int choice = this.askInt(INPUT_PROMPT, 0, options.size());

        if (choice == 0) {
            return null;
        }

        return options.get(choice - 1);
    }
}
