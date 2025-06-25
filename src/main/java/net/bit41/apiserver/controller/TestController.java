package net.bit41.apiserver.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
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
    private final ObjectMapper jsonMapper;

    @GetMapping("/hello")
    public String hello(HttpServletRequest request) {
        log.info("!!!!!!!!!! Hello World !!!!!!!!!!");
        log.info("Remote IP: {}", request.getRemoteAddr());

        return "Hello, World! " + request.getRemoteAddr();
    }

    @PostMapping("/code")
    public ModelCode code(@RequestBody TestRunRequest body) throws JsonProcessingException {
        var projectString = jsonMapper.writeValueAsString(body.project());
        return codeMaker.modelCodeGenerator(projectString, body.codeLang());
    }

    @PostMapping("/run")
    public TestRunResponse run(@RequestBody TestRunRequest body) throws JsonProcessingException {
        var projectString = jsonMapper.writeValueAsString(body.project());
        var code = codeMaker.modelCodeGenerator(projectString, body.codeLang());

        var runner = new CodeRunner(fileManager, code);
        runner.init();

        var result = runner.run();

        return new TestRunResponse(result.getExitCode(), result.getStdout(), result.getStderr());
    }
}
