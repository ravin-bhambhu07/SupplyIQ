package com.supplyiq.order.service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Component;

import com.supplyiq.order.dto.OrderMetricsResponse;
import com.supplyiq.order.entity.OrderStatus;

@Component
public class OrderMetrics {

    // AtomicLong use krege taki CAS use ho and kuch bhi chute na
    // volatile use nhi krege because
    // maan lo multiple threads ek sath update kr rhi hai to hota kya hai volatile
    // ke case mn
    // 1. fetch
    // 2. add
    // 3. update
    // ab agr fetch ke baad agle 2 operation hone mn jitna time lgta hai utne mn
    // update ho gya to
    private final AtomicLong ordersCreated = new AtomicLong();

    // 2. concurrenthashmap for thread safety and fast hone ki wjh se
    // concurrentHashMap ke fayde =>
    // 1. read volatile se
    // 2. put() agr bucket khali hai to CAS
    // 3. put() agr bucket bhri hai to only usi bucket pe lock bakiyo pe nhi
    private final ConcurrentHashMap<OrderStatus, Long> statusChanges = new ConcurrentHashMap<>();

    // sirf latest value chahiye isliye direct volatile
    private volatile Instant lastOrderAt;

    public void orderCreated(){
        ordersCreated.incrementAndGet();
        lastOrderAt = Instant.now();
    }

    public void statusChanged(OrderStatus status){
        statusChanges.merge(status,1L,Long::sum);
    }

    public OrderMetricsResponse snapshot(){
        return new OrderMetricsResponse(
            ordersCreated.get(),
            Map.copyOf(statusChanges),
            lastOrderAt
        );
    }
}
