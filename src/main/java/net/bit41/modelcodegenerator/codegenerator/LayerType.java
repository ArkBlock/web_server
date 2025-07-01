package net.bit41.modelcodegenerator.codegenerator;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum LayerType {

	@JsonProperty("dense") Dense,
	@JsonProperty("einsum_dense") EinsumDense,
	@JsonProperty("activation") Activation,
	@JsonProperty("embedding") Embedding,
	@JsonProperty("masking") Masking,
	@JsonProperty("identity") Identity,
	@JsonProperty("conv_1d") Conv1D,
	@JsonProperty("conv_2d") Conv2D,
	@JsonProperty("conv_3d") Conv3D,
	@JsonProperty("separable_conv_1d") SeparableConv1D,
	@JsonProperty("separable_conv_2d") SeparableConv2D,
	@JsonProperty("depthwise_conv_1d") DepthwiseConv1D,
	@JsonProperty("depthwise_conv_2d") DepthwiseConv2D,
	@JsonProperty("max_pooling_1d") MaxPooling1D,
	@JsonProperty("max_pooling_2d") MaxPooling2D,
	@JsonProperty("max_pooling_3d") MaxPooling3D,
	@JsonProperty("max_pool_1d") MaxPool1D,
	@JsonProperty("max_pool_2d") MaxPool2D,
	@JsonProperty("max_pool_3d") MaxPool3D,
	@JsonProperty("flatten") Flatten,
}