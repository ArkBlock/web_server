package net.bit41.apiserver.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.dto.TestRunRequest;
import net.bit41.apiserver.dto.TestRunResponse;
import net.bit41.apiserver.task.CodeRunner;
import net.bit41.apiserver.manager.FileManager;
import net.bit41.modelcodegenerator.ModelCode;
import net.bit41.modelcodegenerator.ModelCodeGenerator;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/test")
@Slf4j
@RequiredArgsConstructor
public class TestController {

    private final ModelCodeGenerator codeMaker;
    private final FileManager fileManager;

    @GetMapping("/hello")
    public String hello(HttpServletRequest request) {
        log.info("!!!!!!!!!! Hello World !!!!!!!!!!");
        log.info("Remote IP: {}", request.getRemoteAddr());

        return "Hello, World! " + request.getRemoteAddr();
    }

    @PostMapping("/code")
    public ModelCode code(@RequestBody TestRunRequest body) throws JsonProcessingException {
        return codeMaker.modelCodeGenerator(body.data(), body.lang());
    }

    @PostMapping("/run")
    public TestRunResponse run(@RequestBody TestRunRequest body) throws JsonProcessingException {
        var code = codeMaker.modelCodeGenerator(body.data(), body.lang());

        var runner = new CodeRunner(fileManager, code);
        runner.init();

        var result = runner.run();

        return new TestRunResponse(result.getExitCode(), result.getStdout(), result.getStderr());
    }
}
