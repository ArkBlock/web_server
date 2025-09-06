# syntax=docker/dockerfile:1

FROM tensorflow/tensorflow:2.19.0-gpu

WORKDIR /app

RUN wget https://developer.download.nvidia.com/compute/cuda/repos/ubuntu2204/x86_64/cuda-keyring_1.1-1_all.deb \
    && dpkg -i cuda-keyring_*.deb \
    && rm cuda-keyring_*.deb \
    && apt-get update \
    && apt-get install -y cudnn9-cuda-12

COPY requirements.txt ./

RUN pip install -r requirements.txt

RUN python -c "import keras; keras.datasets.mnist.load_data(); keras.datasets.cifar10.load_data(); keras.datasets.cifar100.load_data(); keras.datasets.fashion_mnist.load_data()"
