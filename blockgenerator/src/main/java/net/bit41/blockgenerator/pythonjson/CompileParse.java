package net.bit41.blockgenerator.pythonjson;

import net.bit41.blockgenerator.modeldto.CompileConfig;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CompileParse {

    public static CompileConfig parseCompile(String line) {
        //Pattern p = Pattern.compile("optimizer=\\\"(.*?)\\\".*loss=\\\"(.*?)\\\".*metrics=\\[(.*?)\\]");
        CompileConfig compileConfig = new CompileConfig();
        Pattern p = Pattern.compile("model\\.compile\\(optimizer=\"(.*?)\",loss=\"(.*?)\",metrics=\\[(.*?)\\]\\)");
        Matcher m = p.matcher(line);
        if (m.find()) {
            compileConfig.optimizer = m.group(1);
            compileConfig.loss = m.group(2);
            compileConfig.metrics = List.of(m.group(3).replace("\"", "").trim());
        }
        return compileConfig;
    }
}
