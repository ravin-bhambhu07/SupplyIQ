package com.supplyiq.order.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

// client -> filters -> controller
// isliye agr koi request mein hmein kuch bhi predefine lgana hai to
// filter use krege ye controller tk pahunchne se phle hi sb lga dega 
// ya check krna ho to bhi yhi kr lege

// CorrelationId ka filter isliye bna rhe hn because
// agr hmein logs mein jake ek request ke logs random na
// dhoondhne ho ki kaunsi layer mn kya hua kahan error aayi 
// to hum ek unique id de dege each request ko taki hum direct
// us id se uske sare logs ek sath nikal skein yhi id correlationId hai
 

// OncePerReuestFilter
// ye is chij ki insurity deta hai ki ye class filter ek req pe ek hi baar chlega
// or spring ko btata hai ki ye class ek FIlter class hai
// fir spring ise direct tomcat ke filter list mein add kr deta hai
@Component
public class CorrelationIdFilter extends OncePerRequestFilter {
    
    public static final String HEADER = "X-Correlation-Id";
    public static final String MDC_KEY = "correlationId";
	
    @Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
                // ye hmein btayegi ki kya request mein phle se to koi correlation id nhi hai
                // mtlb kisi or service ne bheji ho to hum whi use krege wrna hmare wali
		String correlationId = request.getHeader(HEADER);

        // agr khali hai
        if(correlationId == null || correlationId.isBlank() || correlationId.length()>64){
            correlationId = UUID.randomUUID().toString();
        }

        response.setHeader(HEADER, correlationId);

        // MDC
        // ye is tomcat ki current thread ke Threadlocal ka slf4j logger hai MDC
        // ismein hum set kr dete hn correlation id taki khin bhi mil ske
        // try(with resources) isliye use kiya taki closable implement kr skein
        // isliye because agr hmne ye nhi lgaya to ye next time tomcat ye thread kisi or req
        // ke liye use krega to us request ko bhi yhi correlation id mil jayegi
        // because threadlocal mein sb pda rhta hai ye ek gc root hai
        // to closable apne aap is request ki id hta dega kaam hone pe threadlocal se
        try(MDC.MDCCloseable ignored = MDC.putCloseable(MDC_KEY, correlationId)){
            filterChain.doFilter(request,response);
        }

	}
    
}
