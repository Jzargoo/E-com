package com.jzargo.pricing.api;

import com.jzargo.pricing.dto.campaign.CampaignCreateRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pricing/api/v/1.0")
public class CampaignController {

    @PostMapping
    public ResponseEntity<Void> publishCampaign(
            @RequestBody CampaignCreateRequest campaignCreateRequest
            ){

        return ResponseEntity.ok().build();
    }

    @PutMapping
    public ResponseEntity<Void> processCampaignEnrollment(
    ){
        return ResponseEntity.ok().build();
    }
}
