package com.supplyiq.order.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.supplyiq.order.dto.CreateOrderRequest;
import com.supplyiq.order.dto.OrderItemRequest;
import com.supplyiq.order.dto.OrderResponse;
import com.supplyiq.order.entity.Order;
import com.supplyiq.order.entity.OrderStatus;
import com.supplyiq.order.exception.OrderNotFoundException;
import com.supplyiq.order.mapper.OrderMapper;
import com.supplyiq.order.repository.OrderRepository;

@Service
public class OrderService {
    // yahan pe autowier na use krke constructor use krege
    // production mein always constructor injection use kro
    // because @Autowired mein tum feilds final nhi bna skte
    // to immutablity nhi milti isliye constructor injection
    // secomd tumhara feild private hota hai to unit testing mein
    // tumhe repo object private ki wjh se milega hi nhi
    // but constructor mn to tum daal skte ho
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    // slf4j logger for logging of this class
    // slf4j standard hai hibernate, spring, kafka sb yhi use krte hn internally 
    private static final Logger log= LoggerFactory.getLogger(OrderService.class); 
    
    // constructor injection
    OrderService(OrderRepository orderRepository,OrderMapper orderMapper){
        this.orderRepository=orderRepository;
        this.orderMapper=orderMapper;
    }

    // transactional default mn bs unchecked exception pe rollback hota hai
    // checked pe commit kr deta hai
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request){
        Order order=new Order(request.customerId());
        
        for(OrderItemRequest item: request.items()){
            order.addItem(item.productSku(),item.quantity(),item.unitPrice());
        }

        Order savedOrder = orderRepository.saveAndFlush(order);

        log.info("Order created id={} customerId={} total={} ",
            savedOrder.getId(),
            savedOrder.getCustomerId(),
            savedOrder.getTotalAmount()
        );
        return orderMapper.toResponse(savedOrder);
    }


    // Transactional ka fayda read mn ye hai ki
    // order mein items wali list lazy loading hai
    // normal fetch mn wo nhi milti but agr hmein uski jrurat method
    // mein pdi to bina transactional ke bs findbyid wali line mn
    // connection bna hota hai db se uske aage wali line mn nhi
    // but transactional mn connection jb tk method khtm nhi hota pkde rkhte hn
    // to agr hmne getItems() kiya aage method mn to
    // hmein list mil jayegi dubara db se nikalke
    // readOnly = true isliye kiya ki hmne hibernate
    // ko ye instruction di hai ki ye method sirf read ka hai isme kuch update nhi krna
    // because hibernate dirty read chlata hai piche jb bhi
    // koi object db se nikalte hn wo uska snapshot leta hai
    // and last mn dekhta hai agr usme kuch change hua to new value bina hmare save()
    // mthod call kiye wo db mn daal deta hai to isse bchne ke liye or memory bhi km use hogi
    // production mein always read mein ye use hota hai
    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id){
        Order order=orderRepository.findById(id)
        .orElseThrow(
            () -> new OrderNotFoundException(id)
        );

        return orderMapper.toResponse(order);

    }


    // update order status
    @Transactional
    public OrderResponse updateOrderStatus(Long id,OrderStatus nextStatus){
        Order order = orderRepository.findById(id)
        .orElseThrow(() -> new OrderNotFoundException(id));

        OrderStatus oldStatus=order.getStatus();
        order.changeStatus(nextStatus);

        log.info("Order status changed id={} {} -> {}",
            id,
            oldStatus,
            nextStatus
        );
        return orderMapper.toResponse(order);
    }

}
