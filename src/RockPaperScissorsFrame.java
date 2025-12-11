import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.net.URL;
import java.util.*;
import java.util.List;

public class RockPaperScissorsFrame extends JFrame {

    private final List<String> historyList = new ArrayList<>();
    private final Map<String, Integer> playerMoveCount = new HashMap<>();
    private String lastPlayerMove = null;
    private int compScore, playerScore, ties;
    private JTextField playerWinField, computerWinField, tieField;
    private JTextArea historyTextArea;
    private JPanel topPanel, bottomPanel, centerPanel, statsPanel, historyPanel;
    private final java.util.Random random = new java.util.Random();
    private final List<String> choices = Arrays.asList("Rock", "Paper", "Scissors");

    private Strategy cheatStrategy;
    private Strategy randomStrategy;
    private Strategy leastUsedStrategy;
    private Strategy mostUsedStrategy;
    private Strategy lastUsedStrategy;

    public RockPaperScissorsFrame() {
        initializeMoveCount();
        initializeStrategies();
        setupFrame();
        addComponents();
        setVisible(true);
    }

    private void initializeMoveCount() {
        playerMoveCount.put("Rock", 0);
        playerMoveCount.put("Paper", 0);
        playerMoveCount.put("Scissors", 0);
    }
    private void initializeStrategies() {
        cheatStrategy = new Cheat();
        randomStrategy = new Random(random, choices);
        leastUsedStrategy = new LeastUsed();
        mostUsedStrategy = new MostUsed();
        lastUsedStrategy = new LastUsed();
    }

    private void setupFrame() {
        setTitle("Rock Paper Scissors Game");
        setSize(600, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(240, 240, 240));
    }

    private void addComponents() {
        topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        topPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        bottomPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(new EmptyBorder(10, 20, 20, 20));
        statsPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        statsPanel.setBorder(new LineBorder(Color.GRAY));
        historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBorder(new LineBorder(Color.GRAY));

        Dimension btnSize = new Dimension(120, 120);
        GameButtonListener gameListener = new GameButtonListener();

        JButton rockButton = createGameButton("fist.png", "Rock", btnSize, gameListener);
        JButton paperButton = createGameButton("paper.png", "Paper", btnSize, gameListener);
        JButton scissorsButton = createGameButton("scissors.png", "Scissors", btnSize, gameListener);
        JButton quitButton = new JButton("Quit");
        quitButton.setPreferredSize(new Dimension(100, 40));
        quitButton.addActionListener(e -> System.exit(0));

        topPanel.add(rockButton);
        topPanel.add(paperButton);
        topPanel.add(scissorsButton);
        topPanel.setBorder(new LineBorder(Color.WHITE, 10));
        bottomPanel.add(quitButton);

        JLabel playerLabel = new JLabel("Player Wins:", SwingConstants.CENTER);
        playerWinField = new JTextField(String.valueOf(playerScore));
        playerWinField.setEditable(false);
        playerWinField.setHorizontalAlignment(JTextField.CENTER);

        JLabel computerLabel = new JLabel("Computer Wins:", SwingConstants.CENTER);
        computerWinField = new JTextField(String.valueOf(compScore));
        computerWinField.setEditable(false);
        computerWinField.setHorizontalAlignment(JTextField.CENTER);

        JLabel tieLabel = new JLabel("Ties:", SwingConstants.CENTER);
        tieField = new JTextField(String.valueOf(ties));
        tieField.setEditable(false);
        tieField.setHorizontalAlignment(JTextField.CENTER);

        statsPanel.add(playerLabel);
        statsPanel.add(playerWinField);
        statsPanel.add(computerLabel);
        statsPanel.add(computerWinField);
        statsPanel.add(tieLabel);
        statsPanel.add(tieField);

        JLabel historyLabel = new JLabel("Game History", SwingConstants.CENTER);
        historyTextArea = new JTextArea();
        historyTextArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(historyTextArea);

        historyPanel.add(historyLabel, BorderLayout.NORTH);
        historyPanel.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(statsPanel, BorderLayout.NORTH);
        centerPanel.add(historyPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(bottomPanel, BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JButton createGameButton(String iconPath, String text, Dimension size, java.awt.event.ActionListener listener) {
        JButton button = new JButton(getScaledIcon(iconPath, 80, 80));
        button.setPreferredSize(size);
        button.setText(text);
        button.setHorizontalTextPosition(JButton.CENTER);
        button.setVerticalTextPosition(JButton.BOTTOM);
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.addActionListener(listener);
        return button;
    }
    private ImageIcon getScaledIcon(String path, int width, int height) {
        URL imageUrl = getClass().getResource(path);
        if (imageUrl != null) {
            ImageIcon icon = new ImageIcon(imageUrl);
            Image image = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(image);
        } else {
            System.err.println("Image not found: " + path);
            return new ImageIcon();
        }
    }


    private String selectStrategyAndGetMove(String playerMove) {
        int probability = random.nextInt(100) + 1;
        String computerMove;

        if (probability <= 10) {
            computerMove = cheatStrategy.getMove(playerMove);
            return computerMove + " (Cheat)";
        } else if (probability <= 30) {
            computerMove = leastUsedStrategy.getMove(playerMove);
            return computerMove + " (Least Used)";
        } else if (probability <= 50) {
            computerMove = mostUsedStrategy.getMove(playerMove);
            return computerMove + " (Most Used)";
        } else if (probability <= 70) {
            computerMove = lastUsedStrategy.getMove(playerMove);
            return computerMove + " (Last Used)";
        } else {
            computerMove = randomStrategy.getMove(playerMove);
            return computerMove + " (Random)";
        }
    }

    private void determineResults(String playerMove) {
        playerMoveCount.put(playerMove, playerMoveCount.get(playerMove) + 1);
        lastPlayerMove = playerMove;

        String strategyAndMove = selectStrategyAndGetMove(playerMove);
        String[] parts = strategyAndMove.split(" \\(");
        String compMove = parts[0];
        String strategy = "(" + parts[1];

        String resultMessage = "";

        if (compMove.equals(playerMove)) {
            ties++;
            resultMessage = "It's a tie!";
        } else if (compMove.equals("Rock")) {
            if (playerMove.equals("Paper")) {
                playerScore++;
                resultMessage = "Paper covers Rock. You win!";
            } else {
                compScore++;
                resultMessage = "Rock smashes Scissors. Computer wins!";
            }
        } else if (compMove.equals("Paper")) {
            if (playerMove.equals("Scissors")) {
                playerScore++;
                resultMessage = "Scissors cuts Paper. You win!";
            } else {
                compScore++;
                resultMessage = "Paper covers Rock. Computer wins!";
            }
        } else if (compMove.equals("Scissors")) {
            if (playerMove.equals("Rock")) {
                playerScore++;
                resultMessage = "Rock smashes Scissors. You win!";
            } else {
                compScore++;
                resultMessage = "Scissors cuts Paper. Computer wins!";
            }
        }

        String fullResult = "Player: " + playerMove + ", Computer: " + compMove + " - " + resultMessage + " Computer: " + strategy;
        historyList.add(fullResult);
        updateStats();
        updateHistory();
    }
    private void updateStats() {
        playerWinField.setText(String.valueOf(playerScore));
        computerWinField.setText(String.valueOf(compScore));
        tieField.setText(String.valueOf(ties));
    }

    private void updateHistory() {
        historyTextArea.setText("");
        for (String recent : historyList) {
            historyTextArea.append(recent + "\n");
        }
        historyTextArea.setCaretPosition(historyTextArea.getDocument().getLength());
    }

    private class GameButtonListener implements java.awt.event.ActionListener {
        @Override
        public void actionPerformed(ActionEvent ae) {
            JButton source = (JButton) ae.getSource();
            String buttonText = source.getText();
            determineResults(buttonText);
        }
    }

    private class LeastUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            String leastUsedMove = "Rock";
            int minCount = playerMoveCount.get("Rock");

            if (playerMoveCount.get("Paper") < minCount) {
                leastUsedMove = "Paper";
                minCount = playerMoveCount.get("Paper");
            }
            if (playerMoveCount.get("Scissors") < minCount) {
                leastUsedMove = "Scissors";
            }

            switch (leastUsedMove) {
                case "Rock":
                    return "Paper";
                case "Paper":
                    return "Scissors";
                case "Scissors":
                    return "Rock";
                default:
                    return "Rock";
            }
        }
    }

    private class MostUsed implements Strategy {

        @Override
        public String getMove(String playerMove) {
            String mostUsedMove = "Rock";
            int maxCount = playerMoveCount.get("Rock");

            if (playerMoveCount.get("Paper") > maxCount) {
                mostUsedMove = "Paper";
                maxCount = playerMoveCount.get("Paper");
            }
            if (playerMoveCount.get("Scissors") > maxCount) {
                mostUsedMove = "Scissors";
            }
            switch (mostUsedMove) {
                case "Rock":
                    return "Paper";
                case "Paper":
                    return "Scissors";
                case "Scissors":
                    return "Rock";
                default:
                    return "Rock";
            }
        }
    }

    private class LastUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            if (lastPlayerMove == null) {
                int randomIndex = random.nextInt(choices.size());
                return choices.get(randomIndex);
            }

            switch (lastPlayerMove) {
                case "Rock":
                    return "Paper";
                case "Paper":
                    return "Scissors";
                case "Scissors":
                    return "Rock";
                default:
                    return "Rock";
            }
        }
    }
}

