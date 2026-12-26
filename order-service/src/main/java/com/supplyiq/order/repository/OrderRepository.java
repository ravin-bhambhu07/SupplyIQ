package com.supplyiq.order.repository;
import com.supplyiq.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order,Long> {
    
}

// orderItem ki repo alg nhi bnegi only order ke through hi save hoga
// because sidha kisine item save kr diya to hmare order ki list
// mn wo hoga hi nhi and total bhi glt ho jayega