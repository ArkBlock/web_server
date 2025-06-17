package net.bit41.apiserver.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class TestController {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @PostMapping("/run")
    public void run() {
        logger.info("!!!!!!!!!!!!!!!!!!!!! Hello World !!!!!!!!!!!!!!!!!!");
    }
}
