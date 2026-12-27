package com.jzargo.pricing.helper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class GlobalLogger {

    public static void logRepeatedMessage(String messageId){
        log.debug("Caught a repeated message with message id {}", messageId);
    }

    public static void logCreatedCommand(Long productId){
        log.info("Created base price for product id {}", productId);
    }

    public static void logUnknownMessage(){
        log.debug("Caught an unknown message");
    }

    public static void logStartingProcessing(String action) {
        log.debug("Starting processing: {}", action);
    }

    public static void finishProcessing(String action) {
        log.info("Finished processing {}", action);
    }
}
