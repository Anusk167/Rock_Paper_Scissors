/**
 * Random Strategy implementation for Rock Paper Scissors.
 * The computer picks a random move regardless of the player's move.
 */
public class Random implements Strategy {
    private final java.util.Random random;
    private final java.util.List<String> choices;

    /**
     * Constructs a Random strategy with the given Random instance and choices.
     *
     * @param random The Random instance to use for generating choices
     * @param choices The list of available choices ("Rock", "Paper", "Scissors")
     */
    public Random(java.util.Random random, java.util.List<String> choices) {
        this.random = random;
        this.choices = choices;
    }

    /**
     * Gets a random computer move.
     *
     * @param playerMove The player's move (ignored in this strategy)
     * @return A randomly selected move: "Rock", "Paper", or "Scissors"
     */
    @Override
    public String getMove(String playerMove) {
        int randomIndex = random.nextInt(choices.size());
        return choices.get(randomIndex);
    }
}

