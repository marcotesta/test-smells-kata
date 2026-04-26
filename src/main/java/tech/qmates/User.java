package tech.qmates;

class User {
    private final String username;
    private final String email;
    private final String role;
    private boolean active;

    public User(String username, String email, String role, boolean active) {
        this.username = username;
        this.email = email;
        this.role = role;
        this.active = active;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }
}

