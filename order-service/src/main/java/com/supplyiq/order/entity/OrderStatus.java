package com.supplyiq.order.entity;

import java.util.Set;

// in sbhi ko 0 se n tk series mn numbers assign hote hn jinhe ordinals bolte hn
// ordinal pe jyada trust nhi krna chahiye agr code ka 
// logic ordinals ke base pe likh diya or kl ko kisine
// bichh mn koi nya status dal diya to sb khraab
// jpa default ordinal hi use krta hai
// isliye production mein entity mein hmesha 
// @Enumerated(EnumType.STRING) lagao jo actual
// string like "CONFIRMED" save krta hai db mn

public enum OrderStatus {
    // enum class ka new keyword e object nhi bn skta
    // enum class mein ye sare status is class ke objects hi hai
    // enum class mn ye objects one by one bnte hn to
    // CONFIRMED PLACED se phle call nhi hoga because wo agli line mn bna hai

    PLACED,
    CONFIRMED,
    SHIPPED,
    DELIVERED,
    CANCELLED;

    // kaun kaunse operations allowed hn number wise arrange kr die
    public Set<OrderStatus> allowedNext() {
        return switch (this) {
            case PLACED -> Set.of(CONFIRMED, CANCELLED);
            case CONFIRMED -> Set.of(SHIPPED, CANCELLED);
            case SHIPPED -> Set.of(DELIVERED);
            case DELIVERED -> Set.of();
            case CANCELLED -> Set.of();
        };
    }

    // check krna ki next kaunsa status object allowed hai map mein
    public boolean canTransitionTo(OrderStatus next) {
        return allowedNext().contains(next);
    }

    // isTerminal btayega ki order khtm ho chuka hai ya nhi
    public boolean isTerminal() {
        return allowedNext().isEmpty();
    }
}
