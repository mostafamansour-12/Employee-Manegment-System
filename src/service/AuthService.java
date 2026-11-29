package service;

public class AuthService {
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "1234";

    public boolean login(String user, String pass) {
        return USERNAME.equals(user) && PASSWORD.equals(pass);
    }
}
