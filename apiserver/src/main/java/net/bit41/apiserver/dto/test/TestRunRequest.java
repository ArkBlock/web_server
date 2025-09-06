package net.bit41.apiserver.dto.test;

import net.bit41.blockdata.CodeLang;
import net.bit41.blockdata.modeldto.ModelConfig;

public record TestRunRequest(
        CodeLang codeLang,
        ModelConfig project
) {
}
