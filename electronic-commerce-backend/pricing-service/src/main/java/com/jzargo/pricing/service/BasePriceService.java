package com.jzargo.pricing.service;

import com.jzargo.core.command.createProductSaga.PricingCommand;

public interface BasePriceService {
    Long publishBasePrice(PricingCommand command);
}
