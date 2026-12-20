package com.jzargo.pricing.service;

import com.jzargo.core.command.createProductSaga.PricingCommand;
import com.jzargo.core.command.createProductSaga.PricingCompensationCommand;

public interface BasePriceService {
    void publishBasePrice(PricingCommand command, String ik);

    void compensateBasePrice(PricingCompensationCommand command, String ik);
}
