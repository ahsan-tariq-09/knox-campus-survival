package edu.knox.campussurvival.model;

import edu.knox.campussurvival.enums.Difficulty;
import edu.knox.campussurvival.enums.ResultType;

public class LeaderboardEntry {
    private Long id;
    private String playerName;
    private int finalScore;
    private ResultType resultType;
    private Difficulty difficulty;
    private int finalMoney;
    private int finalGrades;
    private int finalStress;
    private String completedAt;

    public LeaderboardEntry() {
    }

    public LeaderboardEntry(Long id, String playerName, int finalScore, ResultType resultType, Difficulty difficulty,
                            int finalMoney, int finalGrades, int finalStress, String completedAt) {
        this.id = id;
        this.playerName = playerName;
        this.finalScore = finalScore;
        this.resultType = resultType;
        this.difficulty = difficulty;
        this.finalMoney = finalMoney;
        this.finalGrades = finalGrades;
        this.finalStress = finalStress;
        this.completedAt = completedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public int getFinalScore() {
        return finalScore;
    }

    public void setFinalScore(int finalScore) {
        this.finalScore = finalScore;
    }

    public ResultType getResultType() {
        return resultType;
    }

    public void setResultType(ResultType resultType) {
        this.resultType = resultType;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public int getFinalMoney() {
        return finalMoney;
    }

    public void setFinalMoney(int finalMoney) {
        this.finalMoney = finalMoney;
    }

    public int getFinalGrades() {
        return finalGrades;
    }

    public void setFinalGrades(int finalGrades) {
        this.finalGrades = finalGrades;
    }

    public int getFinalStress() {
        return finalStress;
    }

    public void setFinalStress(int finalStress) {
        this.finalStress = finalStress;
    }

    public String getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(String completedAt) {
        this.completedAt = completedAt;
    }
}
