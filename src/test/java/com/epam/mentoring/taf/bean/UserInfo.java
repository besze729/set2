package com.epam.mentoring.taf.bean;

public class UserInfo {

    private String userName;
    private String email;
    private String passwd;

    public UserInfo(String userName, String email, String passwd) {
        this.userName = userName;
        this.email = email;
        this.passwd = passwd;
    }

    public String getUserName() {
        return userName;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswd() {
        return passwd;
    }

}
