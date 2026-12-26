package com.supplyiq.order.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;

import java.math.BigDecimal;

import java.util.*;

import com.supplyiq.order.exception.InvalidOrderStatusException;

@Entity
@Table(name = "orders")
@Getter
// ab sirf hibernate khali constructor bna payega hum code mn nhi bna payege
// isse aadhi adhuri values ka constructor nhi bnega code mein
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order extends BaseEntity {

    @Column(nullable=false)
    private Long customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=20)
    private OrderStatus status;

    @Column(nullable=false, precision = 12, scale=2)
    private BigDecimal totalAmount;

    public Order(Long customerId){
        this.customerId=customerId;
        this.status=OrderStatus.PLACED;
        this.totalAmount=BigDecimal.ZERO;
    }
    
    // agr hum setter bnate to koi bhi kisi bhi status ko
    // daal skta hai or fir order ki state invalid ho jayegi


    // order items 
    // mappedBy hibernate ko btata hai ki order name ki feild hai usse
    // save krna hai jo OrderItem class mn hai is wale ko nhi.
    // cascadeType.ALL mtlb order pe jo kro wo items pe bhi kro save ya delete ek sath
    // orphanRemoval=true means agr item list se hta to db se bhi delete kro
    @OneToMany(mappedBy = "order",cascade = CascadeType.ALL, orphanRemoval=true)
    private List<OrderItem> items=new ArrayList<>();

    public void addItem(String productSku, int quantity, BigDecimal unitPrice){
        OrderItem item=new OrderItem(this,productSku,quantity,unitPrice);
        items.add(item);
        totalAmount=totalAmount.add(item.getTotalPrice());
    }

    public List<OrderItem> getItems(){
        return Collections.unmodifiableList(items);
    };

    // check kro order status jo new dalna hai wo eligible hai ya nhi
    public void changeStatus(OrderStatus next){
        if(!status.canTransitionTo(next)){
            throw new InvalidOrderStatusException(status,next);
        }
        this.status=next;
    }
}
