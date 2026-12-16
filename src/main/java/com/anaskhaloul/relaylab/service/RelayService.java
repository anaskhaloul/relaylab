package com.anaskhaloul.relaylab.service;

import com.anaskhaloul.relaylab.api.ApiModels;
import com.anaskhaloul.relaylab.domain.*;
import com.anaskhaloul.relaylab.repo.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RelayService {
    private final EndpointRepository endpoints; private final DeliveryRepository deliveries; private final AttemptRepository attempts; private final ObjectMapper mapper;
    public RelayService(EndpointRepository e,DeliveryRepository d,AttemptRepository a,ObjectMapper m){endpoints=e;deliveries=d;attempts=a;mapper=m;}
    @Transactional(readOnly=true) public List<ApiModels.EndpointView> endpoints(){return endpoints.findAll().stream().map(ApiModels.EndpointView::new).collect(Collectors.toList());}
    @Transactional public ApiModels.EndpointView toggle(Long id){WebhookEndpoint e=endpoints.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Endpoint not found."));e.toggle();return new ApiModels.EndpointView(e);}
    @Transactional(readOnly=true) public List<ApiModels.DeliveryView> deliveries(){return deliveries.findTop100ByOrderByCreatedAtDesc().stream().map(this::view).collect(Collectors.toList());}
    @Transactional public List<ApiModels.DeliveryView> publish(ApiModels.EventInput in){
        if(in.eventType==null||in.eventType.trim().isEmpty()||in.eventType.length()>80)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"eventType must contain 1 to 80 characters.");
        String key=in.idempotencyKey==null||in.idempotencyKey.trim().isEmpty()?UUID.randomUUID().toString():in.idempotencyKey.trim();
        if(key.length()>100)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"idempotencyKey is too long.");
        String payload;try{payload=mapper.writeValueAsString(in.payload==null?Collections.emptyMap():in.payload);}catch(Exception ex){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Payload must be valid JSON.");}
        List<ApiModels.DeliveryView> result=new ArrayList<>();
        for(WebhookEndpoint endpoint:endpoints.findAll())if(endpoint.isEnabled()&&(endpoint.getEventFilter().equals("*")||endpoint.getEventFilter().equals(in.eventType))){
            WebhookDelivery d;if(deliveries.existsByEndpoint_IdAndIdempotencyKey(endpoint.getId(),key)){d=deliveries.findByEndpoint_IdAndIdempotencyKey(endpoint.getId(),key).get();}
            else{d=deliveries.save(new WebhookDelivery(endpoint,in.eventType,payload,key));attempt(d);}
            result.add(view(d));
        }
        return result;
    }
    @Transactional public ApiModels.DeliveryView retry(Long id){WebhookDelivery d=deliveries.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Delivery not found."));if(d.getStatus()==DeliveryStatus.DELIVERED)throw new ResponseStatusException(HttpStatus.CONFLICT,"A delivered event cannot be retried.");d.rescheduleNow();attempt(d);return view(d);}
    @Scheduled(fixedDelay=3000) @Transactional public void retryDue(){Instant now=Instant.now();for(WebhookDelivery d:deliveries.findAll())if((d.getStatus()==DeliveryStatus.RETRYING||d.getStatus()==DeliveryStatus.PENDING)&&d.getNextAttemptAt()!=null&&!d.getNextAttemptAt().isAfter(now))attempt(d);}
    @Transactional(readOnly=true) public ApiModels.DashboardView dashboard(){List<WebhookDelivery> all=deliveries.findAll();ApiModels.DashboardView d=new ApiModels.DashboardView();d.endpoints=endpoints.count();d.activeEndpoints=endpoints.findAll().stream().filter(WebhookEndpoint::isEnabled).count();d.deliveries=all.size();d.delivered=all.stream().filter(x->x.getStatus()==DeliveryStatus.DELIVERED).count();d.failed=all.stream().filter(x->x.getStatus()==DeliveryStatus.FAILED).count();d.retrying=all.stream().filter(x->x.getStatus()==DeliveryStatus.RETRYING||x.getStatus()==DeliveryStatus.PENDING).count();d.successRate=all.isEmpty()?100:Math.round(100.0*d.delivered/all.size());d.endpointList=endpoints();d.recent=deliveries();return d;}
    private void attempt(WebhookDelivery d){boolean ok=new Random().nextInt(100)<d.getEndpoint().getReliability();d.recordAttempt(ok);deliveries.save(d);attempts.save(new DeliveryAttempt(d,d.getAttempts(),ok?202:503,ok?"Accepted by simulated receiver":"Simulated receiver timeout"));}
    private ApiModels.DeliveryView view(WebhookDelivery d){return new ApiModels.DeliveryView(d,attempts.findByDelivery_IdOrderByAttemptNumberAsc(d.getId()));}
}
