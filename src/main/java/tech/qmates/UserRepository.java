package tech.qmates;

import java.util.HashMap;
import java.util.Map;

class UserRepository {
    private final Map<String, User> store = new HashMap<>();

    public void save(User user) {
        store.put(user.getUsername(), user);
    }

    public User findByUsername(String id) {
        return store.get(id);
    }

    public int count() {
        return store.size();
    }

    public void clear() {
        store.clear();
    }
}
