package com.jzargo.pricing.entity.campaign;

import com.jzargo.pricing.entity.Status;
import com.jzargo.pricing.entity.promotion.Promotion;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Entity
@Table
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Campaign {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private Status status;

    private Instant startsAt;
    private Instant endsAt;

    @OneToOne
    @JoinColumn(name = "promotion_id")
    private Promotion promotion;

    @OneToMany(mappedBy = "campaign")
    private List<CampaignEnrollment> enrollments;
}
