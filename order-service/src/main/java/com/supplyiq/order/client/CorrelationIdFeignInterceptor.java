package com.supplyiq.order.client;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import com.supplyiq.order.filter.CorrelationIdFilter;

import feign.RequestInterceptor;
import feign.RequestTemplate;

@Component
public class CorrelationIdFeignInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
   
        String correlationId = MDC.get(CorrelationIdFilter.MDC_KEY);
        if(correlationId!=null){
            template.header(CorrelationIdFilter.HEADER,correlationId);
        }
    }
    
}
