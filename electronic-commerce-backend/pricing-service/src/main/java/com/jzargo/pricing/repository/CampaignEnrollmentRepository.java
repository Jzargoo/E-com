package com.jzargo.pricing.repository;

import com.jzargo.pricing.entity.CampaignEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CampaignEnrollmentRepository extends JpaRepository<CampaignEnrollment, Long> {
}