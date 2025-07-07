package net.bit41.blockintellisense.modelerrorv2.modeldto;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum InputType {

    @JsonProperty("mnist") Mnist,
    @JsonProperty("cifar10") Cifar10,
    @JsonProperty("cifar100") Cifar100,
    @JsonProperty("fashion_mnist") FashionMnist,
    @JsonProperty("california_housing") CaliforniaHousing,
    @JsonProperty("custom") Custom,
}
