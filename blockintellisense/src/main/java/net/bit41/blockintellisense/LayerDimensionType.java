package net.bit41.blockintellisense;

import com.fasterxml.jackson.annotation.JsonProperty;
import net.bit41.blockdata.LayerType;

// 0은 어떤 형식이라도 받을 수 있음
public enum LayerDimensionType{
	// Dense 계열: 2차원 입력, 2차원 출력
	@JsonProperty("dense") Dense(2, 2),
	@JsonProperty("lstm") LSTM(3, 2),
	@JsonProperty("simple_rnn") SimpleRNN(3, 2),
	@JsonProperty("einsum_dense") EinsumDense(2, 2),

	// 차원 변경 없는 Point-wise 연산: 가변 차원 유지
	@JsonProperty("activation") Activation(0,0),
	@JsonProperty("dropout") Dropout(0,0),
	@JsonProperty("masking") Masking(0,0),
	@JsonProperty("identity") Identity(0,0),
	@JsonProperty("batch_normalization") BatchNormalization(0,0),

	// Embedding: 2차원 입력 -> 3차원 출력
	@JsonProperty("embedding") Embedding(2, 3),

	// Convolution 계열: N-D 입력 -> N-D 출력
	@JsonProperty("conv_1d") Conv1D(3, 3),
	@JsonProperty("conv_2d") Conv2D(4, 4),
	@JsonProperty("conv_3d") Conv3D(5, 5),
	@JsonProperty("separable_conv_1d") SeparableConv1D(3, 3),
	@JsonProperty("separable_conv_2d") SeparableConv2D(4, 4),
	@JsonProperty("depthwise_conv_1d") DepthwiseConv1D(3, 3),
	@JsonProperty("depthwise_conv_2d") DepthwiseConv2D(4, 4),
	@JsonProperty("conv_1d_transpose") Conv1DTranspose(3, 3),
	@JsonProperty("conv_2d_transpose") Conv2DTranspose(4, 4),
	@JsonProperty("conv_3d_transpose") Conv3DTranspose(5, 5),

	// Pooling 계열: N-D 입력 -> N-D 출력
	@JsonProperty("max_pooling_1d") MaxPooling1D(3, 3),
	@JsonProperty("max_pooling_2d") MaxPooling2D(4, 4),
	@JsonProperty("max_pooling_3d") MaxPooling3D(5, 5),
	@JsonProperty("max_pool_1d") MaxPool1D(3, 3),
	@JsonProperty("max_pool_2d") MaxPool2D(4, 4),
	@JsonProperty("max_pool_3d") MaxPool3D(5, 5),
	@JsonProperty("average_pooling_1d") AveragePooling1D(3, 3),
	@JsonProperty("average_pooling_2d") AveragePooling2D(4, 4),
	@JsonProperty("average_pooling_3d") AveragePooling3D(5, 5),

	// Global Pooling: N-D 입력 -> 2차원 출력 (batch, channels)
	@JsonProperty("global_max_pooling_1d") GlobalMaxPooling1D(3, 2),
	@JsonProperty("global_max_pooling_2d") GlobalMaxPooling2D(4, 2),
	@JsonProperty("global_max_pooling_3d") GlobalMaxPooling3D(5, 2),
	@JsonProperty("global_average_pooling_1d") GlobalAveragePooling1D(3, 2),
	@JsonProperty("global_average_pooling_2d") GlobalAveragePooling2D(4, 2),
	@JsonProperty("global_average_pooling_3d") GlobalAveragePooling3D(5, 2),

	// 차원 변환 계열
	@JsonProperty("flatten") Flatten(0, 2),
	@JsonProperty("reshape") Reshape(0,0),   // TODO: 임의의 차원 변환
	@JsonProperty("repeat_vector") RepeatVector(2, 3),
	@JsonProperty("permute") Permute(),   // 차원 순서만 변경
	@JsonProperty("cropping_1d") Cropping1D(3, 3),
	@JsonProperty("cropping_2d") Cropping2D(4, 4),
	@JsonProperty("cropping_3d") Cropping3D(5, 5),
	@JsonProperty("up_sampling_1d") UpSampling1D(3, 3),
	@JsonProperty("up_sampling_2d") UpSampling2D(4, 4),
	@JsonProperty("up_sampling_3d") UpSampling3D(5, 5),
	@JsonProperty("zero_padding_1d") ZeroPadding1D(3, 3),
	@JsonProperty("zero_padding_2d") ZeroPadding2D(4, 4),
	@JsonProperty("zero_padding_3d") ZeroPadding3D(5, 5);

	private final int input_dim;
	private final int output_dim;

	LayerDimensionType() {
		this.input_dim = 0;
		this.output_dim = 0;
	}
	LayerDimensionType(int input_dim , int output_dim) {
		this.input_dim = input_dim !=0 ? input_dim - 1 : 0;
		this.output_dim = output_dim!=0 ? output_dim - 1 : 0;
	}
	public static LayerDimensionType typeToDimensionType(LayerType layerType){
		return LayerDimensionType.valueOf(layerType.name());
	}
	public int input_Dim() {
		return input_dim;
	}
	public int output_Dim(){
		return output_dim;
	}
}