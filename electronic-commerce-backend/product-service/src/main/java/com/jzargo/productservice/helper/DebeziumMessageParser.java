package com.jzargo.productservice.helper;

import com.jzargo.core.command.createProductSaga.*;
import com.jzargo.core.helper.DebeziumParser;
import com.jzargo.productservice.entity.SagaStep;

import java.math.BigDecimal;
import java.util.Map;

public class DebeziumMessageParser extends DebeziumParser {

    private DebeziumMessageParser() {
        super();
    }

    @SuppressWarnings("unchecked")
    public static String getOperationByRoot(Map<String, Object> root) {
        var payload = (Map<String, Object>) root.get("payload");

        return (String) payload.get("op");
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> getAfterByRoot(Map<String, Object> root) {
        var payload = (Map<String, Object>) root.get("payload");

        return (Map<String, Object>) payload.get("after");
    }


    public static SagaProductCreationCommand getSagaCreateCommandByAfter(Map<String, Object> after) {


        Number nid = (Number) after.get("id");

        Long id = nid.longValue();

        String step = (String) after.get("step");

        return switch (SagaStep.valueOf(step)) {


            case PENDING_INVENTORY ->{
                Number shop_nid= (Number) after.get("shop_id");

                Integer shopId = shop_nid.intValue();

                yield new InventoryCommand(id, shopId);
            }


            case PENDING_PRICE -> {
                Double price = (Double) after.get("stock");

                Number shop_nid= (Number) after.get("shop_id");

                Integer shopId = shop_nid.intValue();


                yield new PricingCommand(
                        id,
                        new BigDecimal(price),
                        shopId
                );
            }


            case PENDING_ASSETS -> {
                Number shop_nid= (Number) after.get("shop_id");

                Integer shop_id = shop_nid.intValue();

                yield new AssetsInitializationCommand(id, shop_id);
            }

            case COMPENSATE_INVENTORY -> {
                Number shop_nid= (Number) after.get("shop_id");

                Integer shop_id = shop_nid.intValue();

                yield new CompensateInventoryCommand(id, shop_id);

                }


            case COMPENSATE_ASSETS ->
                    new AssetsCompensationCommand(id);

            case COMPENSATE_PRODUCT ->
                    new CompensateProductCommand(id);


            case COMPENSATE_PRICE ->
                    new CompensatePricingCommand(id);


            case FAILED -> {
                String message =
                        (String) after.getOrDefault("error_message", "");

                yield new FailCreateProductCreation(id, message);
            }

            case FINISHED ->
                    new FinishCreateProductCreation(id);

        };

    }

    public static SagaProductCreationCommand getCompensationCommand(Map<String, Object> after) {

        String step = (String) after.get("step");

        Number nid = (Number) after.get("id");

        Long id = nid.longValue();

        return switch (SagaStep.valueOf(step)) {
            case PENDING_INVENTORY -> {
                Number shop_nid= (Number) after.get("shop_id");

                Integer shop_id = shop_nid.intValue();

                yield new CompensateInventoryCommand(id, shop_id);
            }
            case PENDING_PRICE -> new CompensatePricingCommand(id);
            case PENDING_ASSETS -> new AssetsCompensationCommand(id);
            default ->
                    throw new IllegalStateException("There is not any pending states. There is no need to compensate" + step);
        };

    }

}
