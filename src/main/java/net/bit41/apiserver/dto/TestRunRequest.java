package net.bit41.apiserver.dto;

import net.bit41.codemaker.CodeLang;

public record TestRunRequest(CodeLang lang, String data) {}
