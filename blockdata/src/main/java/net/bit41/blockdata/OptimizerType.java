package net.bit41.blockdata;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum OptimizerType {
	@JsonProperty("sgd") SGD,
	@JsonProperty("rmsprop") RMSprop,
	@JsonProperty("adam") Adam,
	@JsonProperty("adamw") AdamW,
	@JsonProperty("nadam") Nadam,
	@JsonProperty("adadelta") Adadelta,
	@JsonProperty("adamax") Adamax,
	@JsonProperty("muon") Muon,
	@JsonProperty("lossscaleoptimizer") LossScaleOptimizer
}
