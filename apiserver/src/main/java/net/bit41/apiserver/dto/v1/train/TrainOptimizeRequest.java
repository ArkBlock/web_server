package net.bit41.apiserver.dto.v1.train;

import net.bit41.blockdata.CodeLang;
import net.bit41.blockdata.modeldto.ModelConfig;

public record TrainOptimizeRequest(
        CodeLang codeLang,
        ModelConfig project
) {
}
