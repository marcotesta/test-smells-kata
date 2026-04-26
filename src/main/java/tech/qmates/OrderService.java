package tech.qmates;

class OrderService {
    public boolean canPlaceOrder(User user, Cart cart) {
        return user.isActive() && !cart.isEmpty();
    }
}

