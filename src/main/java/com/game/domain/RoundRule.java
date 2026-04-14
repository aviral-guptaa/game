package com.game.domain;

import com.game.domain.converter.StringListConverter;
import com.game.domain.enums.EliminationRuleType;
import com.game.domain.enums.LifelineType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.List;

@Entity
@Table(name = "round_rules")
public class RoundRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @Column(name = "round_number", nullable = false)
    private Integer roundNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "elimination_rule", nullable = false, length = 32)
    private EliminationRuleType eliminationRule;

    @Column(name = "rule_value")
    private Integer ruleValue;

    @Column(name = "survivors_count")
    private Integer survivorsCount;

    @Column(name = "lifelines_enabled", nullable = false)
    private boolean lifelinesEnabled;

    @Convert(converter = StringListConverter.class)
    @Column(name = "allowed_lifelines")
    private List<String> allowedLifelines;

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

    public EliminationRuleType getEliminationRule() {
        return eliminationRule;
    }

    public void setEliminationRule(EliminationRuleType eliminationRule) {
        this.eliminationRule = eliminationRule;
    }

    public Integer getRuleValue() {
        return ruleValue;
    }

    public void setRuleValue(Integer ruleValue) {
        this.ruleValue = ruleValue;
    }

    public Integer getSurvivorsCount() {
        return survivorsCount;
    }

    public void setSurvivorsCount(Integer survivorsCount) {
        this.survivorsCount = survivorsCount;
    }

    public boolean isLifelinesEnabled() {
        return lifelinesEnabled;
    }

    public void setLifelinesEnabled(boolean lifelinesEnabled) {
        this.lifelinesEnabled = lifelinesEnabled;
    }

    public List<String> getAllowedLifelines() {
        return allowedLifelines;
    }

    public void setAllowedLifelines(List<LifelineType> allowedLifelines) {
        this.allowedLifelines = allowedLifelines == null ? List.of() : allowedLifelines.stream().map(Enum::name).toList();
    }
}
