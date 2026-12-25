package com.jzargo.pricing.dto.campaign;

import com.jzargo.pricing.dto.campaign.conditions.CampaignEnrollmentCondition;
import com.jzargo.pricing.dto.campaign.rangePolicy.DiscountRangePolicy;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CampaignCreateRequest {
    @NotNull
    @NotBlank
    private String name;
    private String description;
    @NotNull
    private Instant startsAt;
    @NotNull
    private Instant endsAt;
    @NotNull
    private CampaignEnrollmentCondition campaignEnrollment;
    @NotNull
    private DiscountRangePolicy rangePolicy;
    @NotNull
    @Min(1)
    private Integer priority;
    @NotNull
    @Min(1)
    private BigDecimal budgetLimit;
}
