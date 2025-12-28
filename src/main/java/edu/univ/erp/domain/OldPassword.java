package edu.univ.erp.domain;

import java.sql.Timestamp;

public class OldPassword {
    private int historyId;
    private int userId;
    private String oldHash;
    private Timestamp changeTime;

    public OldPassword() {}

    public OldPassword(int historyId, int userId, String oldHash, Timestamp changeTime) {
        this.historyId = historyId;
        this.userId = userId;
        this.oldHash = oldHash;
        this.changeTime = changeTime;
    }

    // Getters and Setters
    public int getHistoryId() { return historyId; }
    public void setHistoryId(int historyId) { this.historyId = historyId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getOldHash() { return oldHash; }
    public void setOldHash(String oldHash) { this.oldHash = oldHash; }

    public Timestamp getChangeTime() { return changeTime; }
    public void setChangeTime(Timestamp changeTime) { this.changeTime = changeTime; }

    @Override
    public String toString() {
        return "History ID: " + historyId + "\n" +
               "User ID: " + userId + "\n" +
               "Old Hash: " + oldHash +
               "\nChanged At: " + changeTime;
    }
}