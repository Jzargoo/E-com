package com.jzargo.pricing.service;

import com.jzargo.core.command.createProductSaga.PricingCommand;
import com.jzargo.core.command.createProductSaga.PricingCompensationCommand;

public interface BasePriceService {
    Long publishBasePrice(PricingCommand command);

    void compensateBasePrice(PricingCompensationCommand command);
}
