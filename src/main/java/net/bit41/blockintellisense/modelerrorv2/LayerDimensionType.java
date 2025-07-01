package net.bit41.blockintellisense.modelerrorv2;

import com.fasterxml.jackson.annotation.JsonProperty;

// 0은 어떤 형식이라도 받을 수 있음
public enum LayerDimensionType {
	@JsonProperty("input") Input,
	@JsonProperty("dense") Dense(2,2),
	@JsonProperty("flatten") Flatten(0,2),
	@JsonProperty("conv_1d") Conv1D(3,3),
	@JsonProperty("conv_2d") Conv2D(4,4),
	@JsonProperty("conv_3d") Conv3D(5,5),
	@JsonProperty("max_pooling_1d") MaxPooling1D(3,3),
	@JsonProperty("max_pooling_2d") MaxPooling2D(4,4),
	@JsonProperty("max_pooling_3d") MaxPooling3D(5,5),
	@JsonProperty("max_pool_1d") MaxPool1D(3,3),
	@JsonProperty("max_pool_2d") MaxPool2D(4,4),
	@JsonProperty("max_pool_3d") MaxPool3D(5,5),
	;
	private final int input_dim;
	private final int output_dim;

	LayerDimensionType() {
		this.input_dim = 0;
		this.output_dim = 0;
	}
	LayerDimensionType(int input_dim , int output_dim) {
		this.input_dim = input_dim;
		this.output_dim = output_dim;
	}
	public int input_Dim() {
		return input_dim;
	}
	public int output_Dim(){
		return output_dim;
	}
}