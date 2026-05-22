package com.marketing.domain.user.model;

import lombok.Data;

@Data
public class User {
    private Long userId;
    private String nickname;
    private String phone;
    private UserLevel level;
    private Integer points;

    public enum UserLevel {
        NORMAL, VIP, SVIP
    }

    public void addPoints(int points) {
        this.points += points;
    }

    public void deductPoints(int points) {
        if (this.points < points) {
            throw new IllegalStateException("积分不足");
        }
        this.points -= points;
    }
}
