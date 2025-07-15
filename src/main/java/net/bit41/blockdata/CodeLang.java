package net.bit41.blockdata;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum CodeLang {
	@JsonProperty("keras") Keras,
	@JsonProperty("pytorch") Pytorch,
}
