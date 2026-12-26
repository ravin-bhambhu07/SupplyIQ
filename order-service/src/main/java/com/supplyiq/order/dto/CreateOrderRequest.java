package com.supplyiq.order.dto;

import java.util.*;
import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
// record -> Java 16 (2021 launch)
//  - one line class bnana
//  - sare feilds private final
//  - allargsconstructor
//  - getters(),toString(),equals(), hashCode()
// immutable - setters nhi hote ek baar obj bna wo immutable hoga
// class final hoti hai - inheritence not possible
// only ye khud interface implements kr skta hai
public record CreateOrderRequest(
    @NotNull
    @Positive
    Long customerId,

    @NotEmpty
    @Valid // isse validator andr wale items ke sare rules bhi check krega jo hmne OrderItemRequest wale record mn diye hn
    List<OrderItemRequest> items 
) {
  // dto mein getCustomerId() nhi hota
  // sidha req.customerId() hota hai 
  // to jackson record bhrne ke liye constructor use krta hai

}
