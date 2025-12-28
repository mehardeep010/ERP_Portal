package edu.univ.erp.auth.session;

import edu.univ.erp.domain.User;

/**
 * Singleton to hold the currently logged-in user.
 * This is how different screens know "Who am I?".
 */
public class Session {
    private static Session instance;
    private User currentUser;

    private Session() {}

    public static Session getInstance() {
        if (instance == null) {
            instance = new Session();
        }
        return instance;
    }

    public void login(User user) {
        this.currentUser = user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}