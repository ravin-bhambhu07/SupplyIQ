package com.supplyiq.order.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.supplyiq.order.exception.InventoryUnavailableException;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

// ye class bnane ke main reason
// 1. Resilience4j ke annotations proxy se kaam krte hn to inhe alg class chahiye 
// 2. createOrder pe khud pe lgate - retry pura createOrder dubara chlata with db
// 3. orderService mein alg method bnake lgate to is proxy ki wjh se same class mn proxy kaam nhi krti
// Solution
 // alg class and bean bnado sirf inventory ke retry ke lie
// Rejilience4j default Retry bahar and CircuitBreaker andr use krta hai
// agr circuit open - retry nhi chlega

@Component
public class InventoryGateway {
    private static final Logger log=LoggerFactory.getLogger(InventoryGateway.class);

    private final InventoryClient inventoryClient;

    public InventoryGateway(InventoryClient inventoryClient){
        this.inventoryClient=inventoryClient;
    }

    // phle retry then circuit breaker lga diya
    @Retry(name = "inventory", fallbackMethod = "reserveFallback")
    @CircuitBreaker(name = "inventory")
    public ReservationResponse reserve(ReserveStockRequest request){
        return inventoryClient.reserve(request);
    }

    private ReservationResponse reserveFallback(ReserveStockRequest request, RuntimeException ex){
        
        // agr esi exceptions aayi means
        // dikkat hmari call mein hai inventory service shi hai
        // but hmari call shi nhi hai 
        // like quantity avilable quantity se jyada hai
        // stock available nhi hai is type ki dikktein
        // ye direct exception do code ko and inpe retry chlta hi nhi
        if(ex instanceof FeignException.FeignClientException){
            throw ex;
        }


        // retry chla jin calls pe but fail hui all retries tb
        log.warn("Inventory reserve failed after retries, orderId={} reason={}",request.orderId(),ex.getClass().getSimpleName());

        throw new InventoryUnavailableException("Inventory unavailable for reserve",ex);

    }

    @Retry(name = "inventory", fallbackMethod = "releaseFallback")
    @CircuitBreaker(name = "inventory")
    public ReservationResponse release(Long orderId) {
        return inventoryClient.release(orderId);
    }

    private ReservationResponse releaseFallback(Long orderId, RuntimeException ex) {
        if (ex instanceof FeignException.FeignClientException) {
            throw ex;
        }
        log.warn("Inventory release failed after retries, orderId={} reason={}",
                orderId, ex.getClass().getSimpleName());
        throw new InventoryUnavailableException("Inventory unavailable for release", ex);
    }

}
