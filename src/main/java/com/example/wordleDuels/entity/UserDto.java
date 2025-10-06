package com.example.wordleDuels.entity;

public class UserDto {
    private String userName;
    private String email;
    private Integer elo;

    public UserDto() {}

    public UserDto(String userName, String email, Integer elo) {
        this.userName = userName;
        this.email = email;
        this.elo = elo;
    }

    public String getUserName() {
        return userName;
    }

    public String getEmail() {
        return email;
    }

    public Integer getElo() {
        return elo;
    }
    
    public static UserDto fromUser(User user) {
        return new UserDto(user.getUserName(), user.getEmail(), user.getElo());
    }
}
