package com.jzargo.pricing.repository;

import com.jzargo.pricing.entity.campaign.CampaignEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CampaignEnrollmentRepository extends JpaRepository<CampaignEnrollment, Long> {
    Optional<CampaignEnrollment> findByProductId(Long productId);
}