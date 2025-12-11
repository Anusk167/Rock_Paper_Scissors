public class Cheat implements Strategy {
    @Override
    public String getMove(String playerMove) {
        String computerMove;
        switch (playerMove) {
            case "Rock":
                computerMove = "Paper";
                break;
            case "Paper":
                computerMove = "Scissors";
                break;
            case "Scissors":
                computerMove = "Rock";
                break;
            default:
                computerMove = "Rock";
                break;
        }
        return computerMove;
    }
}

