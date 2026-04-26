package tech.qmates;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class Cart {
    private final List<String> items = new ArrayList<>();
    private final String currency;

    public Cart(String currency) {
        this.currency = currency;
    }

    public void addItem(String item) {
        items.add(item);
    }

    public void removeItem(String item) {
        items.remove(item);
    }

    public List<String> getItems() {
        return Collections.unmodifiableList(items);
    }

    public String getCurrency() {
        return currency;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int itemCount() {
        return items.size();
    }
}

