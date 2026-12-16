package com.anaskhaloul.relaylab.config;

import com.anaskhaloul.relaylab.api.ApiModels;
import com.anaskhaloul.relaylab.domain.WebhookEndpoint;
import com.anaskhaloul.relaylab.repo.EndpointRepository;
import com.anaskhaloul.relaylab.service.RelayService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class DemoData {
    @Bean CommandLineRunner seed(EndpointRepository endpoints, RelayService relay){return args->{
        if(endpoints.count()>0)return;
        endpoints.saveAll(Arrays.asList(new WebhookEndpoint("Orders warehouse","order.created",96,true),new WebhookEndpoint("Billing service","order.paid",78,true),new WebhookEndpoint("Customer timeline","*",91,true),new WebhookEndpoint("Fraud review","payment.flagged",42,true)));
        publish(relay,"order.created","evt-order-1042","{\"orderId\":1042,\"total\":129.50,\"currency\":\"USD\"}");
        publish(relay,"order.paid","evt-payment-781","{\"paymentId\":781,\"orderId\":1042,\"status\":\"captured\"}");
        publish(relay,"payment.flagged","evt-risk-208","{\"paymentId\":208,\"reason\":\"velocity-check\"}");
        publish(relay,"order.created","evt-order-1043","{\"orderId\":1043,\"total\":48.00,\"currency\":\"USD\"}");
    };}
    private void publish(RelayService relay,String type,String key,String json){try{ApiModels.EventInput e=new ApiModels.EventInput();e.eventType=type;e.idempotencyKey=key;Map<String,Object> p=new HashMap<>();p.put("sample",json);e.payload=p;relay.publish(e);}catch(Exception ignored){}}
}
