package net.bit41.apiserver.controller;

import net.bit41.apiserver.dto.TestRunRequest;
import net.bit41.codemaker.CodeLang;
import net.bit41.codemaker.CodeManager;
import net.bit41.codemaker.ModelCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/test")
public class TestController {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final CodeManager codeManager;

    public TestController(CodeManager codeManager) {
        this.codeManager = codeManager;
    }

    @GetMapping("/hello")
    public String hello() {
        logger.info("!!!!!!!!!!!!!!!!!!!!! Hello World !!!!!!!!!!!!!!!!!!");

        return "Hello, World!";
    }

    @PostMapping("/run")
    public ModelCode run(@RequestBody TestRunRequest body) {
        return codeManager.createCodeData(body.data(), body.lang());
    }
}
