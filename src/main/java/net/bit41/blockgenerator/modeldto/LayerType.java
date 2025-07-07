package net.bit41.blockgenerator.modeldto;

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
        @JsonProperty("conv_1d_transpose") Conv1DTranspose,
        @JsonProperty("conv_2d_transpose") Conv2DTranspose,
        @JsonProperty("conv_3d_transpose") Conv3DTranspose,

        @JsonProperty("max_pooling_1d") MaxPooling1D,
        @JsonProperty("max_pooling_2d") MaxPooling2D,
        @JsonProperty("max_pooling_3d") MaxPooling3D,
        @JsonProperty("max_pool_1d") MaxPool1D,
        @JsonProperty("max_pool_2d") MaxPool2D,
        @JsonProperty("max_pool_3d") MaxPool3D,
        @JsonProperty("average_pooling_1d") AveragePooling1D,
        @JsonProperty("average_pooling_2d") AveragePooling2D,
        @JsonProperty("average_pooling_3d") AveragePooling3D,
        @JsonProperty("global_max_pooling_1d") GlobalMaxPooling1D,
        @JsonProperty("global_max_pooling_2d") GlobalMaxPooling2D,
        @JsonProperty("global_max_pooling_3d") GlobalMaxPooling3D,
        @JsonProperty("global_average_pooling_1d") GlobalAveragePooling1D,
        @JsonProperty("global_average_pooling_2d") GlobalAveragePooling2D,
        @JsonProperty("global_average_pooling_3d") GlobalAveragePooling3D,

        @JsonProperty("reshape") Reshape,
        @JsonProperty("flatten") Flatten,
        @JsonProperty("repeat_vector") RepeatVector,
        @JsonProperty("permute") Permute,
        @JsonProperty("cropping_1d") Cropping1D,
        @JsonProperty("cropping_2d") Cropping2D,
        @JsonProperty("cropping_3d") Cropping3D,
        @JsonProperty("up_sampling_1d") UpSampling1D,
        @JsonProperty("up_sampling_2d") UpSampling2D,
        @JsonProperty("up_sampling_3d") UpSampling3D,
        @JsonProperty("zero_padding_1d") ZeroPadding1D,
        @JsonProperty("zero_padding_2d") ZeroPadding2D,
        @JsonProperty("zero_padding_3d") ZeroPadding3D
}
