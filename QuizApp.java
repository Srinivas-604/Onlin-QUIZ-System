import javax.swing.*;
import javax.swing.Timer;
import java.util.List;
import java.util.ArrayList;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;


public class QuizApp extends JFrame implements ActionListener {
    JLabel questionLabel, timerLabel;
    JRadioButton[] options = new JRadioButton[4];
    ButtonGroup bg = new ButtonGroup();
    JButton nextBtn, prevBtn, submitBtn;

    List<String[]> questions = new ArrayList<>();
    char[] userAnswers;
    int current = 0;
    int score = 0;
    Timer quizTimer, animationTimer;
    int timeLeft = 15;
    float fadeOpacity = 0f;

    public QuizApp() {
        setTitle("Quiz System");
        setSize(700, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // North: Question + Timer
        JPanel topPanel = new JPanel(new BorderLayout());
        questionLabel = new JLabel("Question here", SwingConstants.LEFT);
        questionLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        questionLabel.setForeground(new Color(0, 0, 0, 0)); // Transparent for animation
        topPanel.add(questionLabel, BorderLayout.CENTER);

        timerLabel = new JLabel("Time: 15", SwingConstants.RIGHT);
        timerLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        timerLabel.setForeground(Color.RED);
        topPanel.add(timerLabel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Center: Options
        JPanel centerPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        for (int i = 0; i < 4; i++) {
            options[i] = new JRadioButton();
            options[i].setFont(new Font("SansSerif", Font.PLAIN, 16));
            options[i].setBackground(Color.WHITE);
            bg.add(options[i]);
            centerPanel.add(options[i]);
        }
        centerPanel.setBackground(Color.WHITE);
        add(centerPanel, BorderLayout.CENTER);

        // South: Buttons
        JPanel bottomPanel = new JPanel();
        nextBtn = createAnimatedButton("Next");
        prevBtn = createAnimatedButton("Previous");
        submitBtn = createAnimatedButton("Submit");

        nextBtn.addActionListener(this);
        prevBtn.addActionListener(this);
        submitBtn.addActionListener(this);

        bottomPanel.add(prevBtn);
        bottomPanel.add(nextBtn);
        bottomPanel.add(submitBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        loadQuestions();
        userAnswers = new char[questions.size()];
        Arrays.fill(userAnswers, ' ');

        getContentPane().setBackground(Color.WHITE);
        displayQuestion(current);
        startTimer();

        setVisible(true);
    }

    JButton createAnimatedButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(new Color(70, 130, 180));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(100, 149, 237));
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(70, 130, 180));
            }
        });
        return btn;
    }

    void loadQuestions() {
        try (BufferedReader br = new BufferedReader(new FileReader("questions.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                questions.add(line.split("\\|"));
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Question file not found!", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }
    }

    void displayQuestion(int index) {
        if (index < 0 || index >= questions.size()) return;
        bg.clearSelection();
        String[] q = questions.get(index);
        questionLabel.setText((index + 1) + ". " + q[0]);
        for (int i = 0; i < 4; i++) {
            options[i].setText(q[i + 1]);
        }
        if (userAnswers[index] != ' ') {
            options[userAnswers[index] - 'A'].setSelected(true);
        }

        prevBtn.setEnabled(index > 0);
        nextBtn.setEnabled(index < questions.size() - 1);

        // Start fade-in animation
        fadeOpacity = 0f;
        questionLabel.setForeground(new Color(0, 0, 0, 0));
        if (animationTimer != null) animationTimer.stop();
        animationTimer = new Timer(50, ev -> {
            fadeOpacity += 0.1f;
            if (fadeOpacity >= 1f) {
                fadeOpacity = 1f;
                animationTimer.stop();
            }
            questionLabel.setForeground(new Color(0f, 0f, 0f, fadeOpacity));
        });
        animationTimer.start();

        resetTimer();
    }

    void startTimer() {
        quizTimer = new Timer(1000, e -> {
            timeLeft--;
            if (timeLeft <= 5) {
                timerLabel.setForeground(timeLeft % 2 == 0 ? Color.RED : Color.BLACK); // flashing
            }
            timerLabel.setText("Time: " + timeLeft);
            if (timeLeft == 0) {
                if (current < questions.size() - 1) {
                    saveAnswer();
                    current++;
                    displayQuestion(current);
                } else {
                    submitQuiz();
                }
            }
        });
        quizTimer.start();
    }

    void resetTimer() {
        timeLeft = 15;
        timerLabel.setForeground(Color.RED);
        timerLabel.setText("Time: " + timeLeft);
    }

    void saveAnswer() {
        for (int i = 0; i < 4; i++) {
            if (options[i].isSelected()) {
                userAnswers[current] = (char) ('A' + i);
                break;
            }
        }
    }

    void submitQuiz() {
        saveAnswer();
        quizTimer.stop();
        if (animationTimer != null) animationTimer.stop();
        score = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (userAnswers[i] == questions.get(i)[5].charAt(0)) {
                score++;
            }
        }
        JOptionPane.showMessageDialog(this,
                "🎉 Quiz Completed!\n\nYour Score: " + score + " / " + questions.size(),
                "Result Summary", JOptionPane.INFORMATION_MESSAGE);
        System.exit(0);
    }

    public void actionPerformed(ActionEvent e) {
        saveAnswer();
        if (e.getSource() == nextBtn) {
            current++;
            displayQuestion(current);
        } else if (e.getSource() == prevBtn) {
            current--;
            displayQuestion(current);
        } else if (e.getSource() == submitBtn) {
            submitQuiz();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(QuizApp::new);
    }
}
