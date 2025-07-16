package net.bit41.apiserver.dto.v1.train;

import net.bit41.blockdata.CodeLang;
import net.bit41.blockdata.modeldto.ModelConfig;

public record TrainErrorRequest(
        CodeLang codeLang,
        ModelConfig project
) {
}
