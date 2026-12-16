package com.anaskhaloul.relaylab.api;

import com.anaskhaloul.relaylab.service.RelayService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api")
public class RelayController {
    private final RelayService relay;
    public RelayController(RelayService relay){this.relay=relay;}
    @GetMapping("/dashboard") public ApiModels.DashboardView dashboard(){return relay.dashboard();}
    @GetMapping("/endpoints") public List<ApiModels.EndpointView> endpoints(){return relay.endpoints();}
    @PutMapping("/endpoints/{id}/toggle") public ApiModels.EndpointView toggle(@PathVariable Long id){return relay.toggle(id);}
    @GetMapping("/deliveries") public List<ApiModels.DeliveryView> deliveries(){return relay.deliveries();}
    @PostMapping("/events") public List<ApiModels.DeliveryView> publish(@RequestBody ApiModels.EventInput input){return relay.publish(input);}
    @PostMapping("/deliveries/{id}/retry") public ApiModels.DeliveryView retry(@PathVariable Long id){return relay.retry(id);}
}
