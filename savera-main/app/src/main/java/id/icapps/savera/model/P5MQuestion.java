package id.icapps.savera.model;

import java.util.HashMap;
import java.util.Map;

public class P5MQuestion {
    private int id;
    private String question;
    private String type; // radio, checkbox, text
    private String[] options;
    private String answer;
    private int maxScore;
    private int textScore;
    private final Map<String, Integer> optionScores = new HashMap<>();

    public P5MQuestion(int id, String question, String type, String[] options) {
        this.id = id;
        this.question = question;
        this.type = type;
        this.options = options;
        this.answer = "";
        this.maxScore = 0;
        this.textScore = 0;
    }

    public P5MQuestion(int id, String question, String type, String[] options, int maxScore) {
        this(id, question, type, options);
        this.maxScore = maxScore;
    }

    public int getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public String getType() {
        return type;
    }

    public String[] getOptions() {
        return options;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(int maxScore) {
        this.maxScore = maxScore;
    }

    public void setTextScore(int textScore) {
        this.textScore = textScore;
    }

    public void setOptionScore(String option, int score) {
        optionScores.put(option, score);
    }

    public int getEarnedScore() {
        if (answer == null || answer.trim().isEmpty()) {
            return 0;
        }

        if ("checkbox".equals(type)) {
            int total = 0;
            String[] selected = answer.split(",");
            for (String raw : selected) {
                String key = raw.trim();
                total += optionScores.getOrDefault(key, 0);
            }
            if (maxScore > 0) {
                return Math.min(total, maxScore);
            }
            return total;
        }

        if ("radio".equals(type)) {
            return optionScores.getOrDefault(answer.trim(), textScore);
        }

        if ("text".equals(type)) {
            if (textScore > 0) {
                return textScore;
            }
            return maxScore > 0 ? maxScore : 0;
        }

        return 0;
    }
}
