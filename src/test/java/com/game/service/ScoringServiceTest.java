package com.game.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.game.domain.Player;
import com.game.domain.Question;
import com.game.domain.enums.QuestionType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScoringServiceTest {

    private final ScoringService scoringService = new ScoringService(new ObjectMapper());

    @Test
    void shouldApplyTimeDecayAndMinPointsForCorrectAnswer() {
        Question question = baseQuestion();
        question.setCorrectAnswerJson("\"Paris\"");
        ScoringService.ScoreResult result = scoringService.evaluate(question, new Player(), "Paris", null, 4_000L, 0);

        assertTrue(result.correct());
        assertEquals(80L, result.pointsAwarded());
    }

    @Test
    void shouldRespectMinimumPointsAndStreakBonus() {
        Question question = baseQuestion();
        question.setCorrectAnswerJson("\"Paris\"");
        question.setStreakBonus(15);
        ScoringService.ScoreResult result = scoringService.evaluate(question, new Player(), "Paris", null, 30_000L, 2);

        assertTrue(result.correct());
        assertEquals(40L, result.pointsAwarded());
    }

    @Test
    void shouldApplyPenaltyForWrongAnswer() {
        Question question = baseQuestion();
        question.setCorrectAnswerJson("\"Paris\"");
        question.setPenalty(25);
        ScoringService.ScoreResult result = scoringService.evaluate(question, new Player(), "London", null, 1_000L, 3);

        assertFalse(result.correct());
        assertEquals(-25L, result.pointsAwarded());
    }

    private Question baseQuestion() {
        Question question = new Question();
        question.setType(QuestionType.MCQ);
        question.setBasePoints(100);
        question.setDecayFactor(5.0);
        question.setMinPoints(10);
        question.setStreakBonus(5);
        question.setPenalty(0);
        return question;
    }
}
