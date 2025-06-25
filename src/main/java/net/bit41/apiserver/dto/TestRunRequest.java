package net.bit41.apiserver.dto;

import net.bit41.modelcodegenerator.CodeLang;

public record TestRunRequest(
        CodeLang codeLang,
        Object project
) {}
