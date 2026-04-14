package com.game.service;

import com.game.domain.Game;
import com.game.domain.Question;
import com.game.dto.CreateQuestionRequest;
import com.game.exception.ApiException;
import com.game.repository.QuestionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final MediaStorageService mediaStorageService;

    public QuestionService(QuestionRepository questionRepository, MediaStorageService mediaStorageService) {
        this.questionRepository = questionRepository;
        this.mediaStorageService = mediaStorageService;
    }

    @Transactional
    public Question createQuestion(Game game, CreateQuestionRequest request, MultipartFile mediaFile) {
        if (request.basePoints() == null || request.minPoints() == null || request.streakBonus() == null || request.penalty() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Scoring fields are required");
        }
        Question question = new Question();
        question.setGame(game);
        question.setRoundNumber(request.roundNumber());
        question.setType(request.type());
        question.setText(request.text());
        question.setMediaUrl(mediaStorageService.store(mediaFile));
        question.setOptionsJson(request.optionsJson());
        question.setCorrectAnswerJson(request.correctAnswerJson());
        question.setBasePoints(request.basePoints());
        question.setDecayFactor(request.decayFactor());
        question.setMinPoints(request.minPoints());
        question.setStreakBonus(request.streakBonus());
        question.setPenalty(request.penalty());
        question.setTimeLimitSeconds(request.timeLimitSeconds());
        question.setBlurTimeBandsJson(request.blurTimeBandsJson());
        question.setDifficultyTag(request.difficultyTag());
        question.setAllowMultipleCorrect(request.allowMultipleCorrect());
        question.setRapidFireEnabled(request.rapidFireEnabled());
        question.setAudioPlaybackMode(request.audioPlaybackMode());
        return questionRepository.save(question);
    }
}
