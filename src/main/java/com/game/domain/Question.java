package com.game.domain;

import com.game.domain.enums.AudioPlaybackMode;
import com.game.domain.enums.QuestionType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @Column(name = "round_number", nullable = false)
    private Integer roundNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private QuestionType type;

    @Lob
    @Column(nullable = false)
    private String text;

    @Column(name = "media_url")
    private String mediaUrl;

    @Lob
    @Column(name = "options_json")
    private String optionsJson;

    @Lob
    @Column(name = "correct_answer_json")
    private String correctAnswerJson;

    @Column(name = "base_points", nullable = false)
    private Integer basePoints;

    @Column(name = "decay_factor", nullable = false)
    private Double decayFactor;

    @Column(name = "min_points", nullable = false)
    private Integer minPoints;

    @Column(name = "streak_bonus", nullable = false)
    private Integer streakBonus;

    @Column(nullable = false)
    private Integer penalty;

    @Column(name = "time_limit_seconds", nullable = false)
    private Integer timeLimitSeconds;

    @Lob
    @Column(name = "blur_time_bands_json")
    private String blurTimeBandsJson;

    @Column(name = "difficulty_tag")
    private String difficultyTag;

    @Column(name = "allow_multiple_correct", nullable = false)
    private boolean allowMultipleCorrect;

    @Column(name = "rapid_fire_enabled", nullable = false)
    private boolean rapidFireEnabled;

    @Enumerated(EnumType.STRING)
    @Column(name = "audio_playback_mode", length = 16)
    private AudioPlaybackMode audioPlaybackMode;

    public Long getId() {
        return id;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public Integer getRoundNumber() {
        return roundNumber;
    }

    public void setRoundNumber(Integer roundNumber) {
        this.roundNumber = roundNumber;
    }

    public QuestionType getType() {
        return type;
    }

    public void setType(QuestionType type) {
        this.type = type;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getMediaUrl() {
        return mediaUrl;
    }

    public void setMediaUrl(String mediaUrl) {
        this.mediaUrl = mediaUrl;
    }

    public String getOptionsJson() {
        return optionsJson;
    }

    public void setOptionsJson(String optionsJson) {
        this.optionsJson = optionsJson;
    }

    public String getCorrectAnswerJson() {
        return correctAnswerJson;
    }

    public void setCorrectAnswerJson(String correctAnswerJson) {
        this.correctAnswerJson = correctAnswerJson;
    }

    public Integer getBasePoints() {
        return basePoints;
    }

    public void setBasePoints(Integer basePoints) {
        this.basePoints = basePoints;
    }

    public Double getDecayFactor() {
        return decayFactor;
    }

    public void setDecayFactor(Double decayFactor) {
        this.decayFactor = decayFactor;
    }

    public Integer getMinPoints() {
        return minPoints;
    }

    public void setMinPoints(Integer minPoints) {
        this.minPoints = minPoints;
    }

    public Integer getStreakBonus() {
        return streakBonus;
    }

    public void setStreakBonus(Integer streakBonus) {
        this.streakBonus = streakBonus;
    }

    public Integer getPenalty() {
        return penalty;
    }

    public void setPenalty(Integer penalty) {
        this.penalty = penalty;
    }

    public Integer getTimeLimitSeconds() {
        return timeLimitSeconds;
    }

    public void setTimeLimitSeconds(Integer timeLimitSeconds) {
        this.timeLimitSeconds = timeLimitSeconds;
    }

    public String getBlurTimeBandsJson() {
        return blurTimeBandsJson;
    }

    public void setBlurTimeBandsJson(String blurTimeBandsJson) {
        this.blurTimeBandsJson = blurTimeBandsJson;
    }

    public String getDifficultyTag() {
        return difficultyTag;
    }

    public void setDifficultyTag(String difficultyTag) {
        this.difficultyTag = difficultyTag;
    }

    public boolean isAllowMultipleCorrect() {
        return allowMultipleCorrect;
    }

    public void setAllowMultipleCorrect(boolean allowMultipleCorrect) {
        this.allowMultipleCorrect = allowMultipleCorrect;
    }

    public boolean isRapidFireEnabled() {
        return rapidFireEnabled;
    }

    public void setRapidFireEnabled(boolean rapidFireEnabled) {
        this.rapidFireEnabled = rapidFireEnabled;
    }

    public AudioPlaybackMode getAudioPlaybackMode() {
        return audioPlaybackMode;
    }

    public void setAudioPlaybackMode(AudioPlaybackMode audioPlaybackMode) {
        this.audioPlaybackMode = audioPlaybackMode;
    }
}
