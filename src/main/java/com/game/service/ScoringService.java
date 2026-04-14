package com.game.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.game.domain.AnswerSubmission;
import com.game.domain.Player;
import com.game.domain.Question;
import com.game.domain.enums.QuestionType;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScoringService {

    private final ObjectMapper objectMapper;

    public ScoringService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ScoreResult evaluate(Question question, Player player, String answerText, String selectedOptionsJson, long timeTakenMs, int streakCount) {
        boolean correct = isCorrect(question, answerText, selectedOptionsJson);
        long points;
        if (question.getType() == QuestionType.OPEN_INPUT) {
            points = 0;
            correct = false;
        } else if (question.getType() == QuestionType.POLL) {
            correct = true;
            points = question.getBasePoints();
        } else if (correct) {
            double raw = question.getBasePoints() - ((timeTakenMs / 1000.0) * question.getDecayFactor());
            points = Math.max(question.getMinPoints(), Math.round(raw)) + ((long) streakCount * question.getStreakBonus());
        } else {
            points = -Math.max(0, question.getPenalty());
        }
        return new ScoreResult(correct, points);
    }

    public long applyManualAward(Player player, long currentPoints, long award) {
        return currentPoints + award;
    }

    public int calculateNewStreak(boolean correct, int currentStreak) {
        return correct ? currentStreak + 1 : 0;
    }

    private boolean isCorrect(Question question, String answerText, String selectedOptionsJson) {
        if (question.getType() == QuestionType.OPEN_INPUT || question.getType() == QuestionType.POLL) {
            return false;
        }
        String expected = question.getCorrectAnswerJson();
        if (expected == null || expected.isBlank()) {
            return false;
        }
        try {
            if (selectedOptionsJson != null && !selectedOptionsJson.isBlank()) {
                List<String> submitted = objectMapper.readValue(selectedOptionsJson, new TypeReference<>() { });
                List<String> correct = objectMapper.readValue(expected, new TypeReference<>() { });
                return submitted.size() == correct.size() && submitted.containsAll(correct);
            }
        } catch (Exception ignored) {
        }
        return answerText != null && answerText.trim().equalsIgnoreCase(expected.replace("\"", "").trim());
    }

    public record ScoreResult(boolean correct, long pointsAwarded) {
    }
}
