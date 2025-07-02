package net.bit41.apiserver.dto.v1.train;

import net.bit41.modelcodegenerator.CodeLang;

public record TrainErrorRequest(
        CodeLang codeLang,
        Object project
) {}
