package net.bit41.apiserver.dto.v1.train;

import net.bit41.modelcodegenerator.CodeLang;
import net.bit41.modelcodegenerator.ModelCode;

public record TrainCodeResponse(
        CodeLang codeLang,
        String code
) {
    public static TrainCodeResponse fromModelCode(ModelCode code) {
        return new TrainCodeResponse(code.getCodeLang(), code.getCode());
    }
}
