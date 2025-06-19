package net.bit41.apiserver.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.dto.TestRunRequest;
import net.bit41.apiserver.dto.TestRunResponse;
import net.bit41.apiserver.manager.CodeRunner;
import net.bit41.apiserver.manager.FileManager;
import net.bit41.codemaker.CodeManager;
import net.bit41.codemaker.ModelCode;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/test")
@Slf4j
public class TestController {

    private final CodeManager codeManager;
    private final FileManager fileManager;

    public TestController(CodeManager codeManager, FileManager fileManager) {
        this.codeManager = codeManager;
        this.fileManager = fileManager;
    }

    @GetMapping("/hello")
    public String hello(HttpServletRequest request) {
        log.info("!!!!!!!!!! Hello World !!!!!!!!!!");
        log.info("Remote IP: {}", request.getRemoteAddr());

        return "Hello, World! " + request.getRemoteAddr();
    }

    @PostMapping("/code")
    public ModelCode code(@RequestBody TestRunRequest body) {
        return codeManager.createCodeData(body.data(), body.lang());
    }

    @PostMapping("/run")
    public TestRunResponse run(@RequestBody TestRunRequest body) {
        var code = codeManager.createCodeData(body.data(), body.lang());

        var runner = new CodeRunner(fileManager, code);
        runner.init();

        var result = runner.run();

        return new TestRunResponse(result.getExitCode(), result.getStdout(), result.getStderr());
    }
}
