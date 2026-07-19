package com.ecommerce.ecommcart.lib;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LoggerWrapper {
    

    public static void infoLog(String message) {
        log.info("\n---LOG---\n{}", message);
    }

}
