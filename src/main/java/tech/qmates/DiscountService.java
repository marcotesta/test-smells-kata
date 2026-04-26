package tech.qmates;

class DiscountService {
    public double apply(Cart cart, String coupon) {
        if ("SAVE10".equals(coupon)) return cart.itemCount() * 10.0;
        return 0.0;
    }
}