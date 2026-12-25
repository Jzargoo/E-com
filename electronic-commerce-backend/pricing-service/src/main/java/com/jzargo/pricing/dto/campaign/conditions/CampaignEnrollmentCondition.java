package com.jzargo.pricing.dto.campaign.conditions;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.jzargo.pricing.dto.campaign.CampaignEnrollmentContext;


@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@FunctionalInterface
public interface CampaignEnrollmentCondition {
    boolean checkCondition(CampaignEnrollmentContext campaignEnrollmentContext);

    default boolean requiresAnalytics() {
        return false;
    }
}
