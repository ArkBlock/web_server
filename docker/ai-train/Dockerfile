# syntax=docker/dockerfile:1

FROM tensorflow/tensorflow:2.19.0-gpu

RUN pip install scikit-learn

RUN python -c "import keras; keras.datasets.mnist.load_data(); keras.datasets.cifar10.load_data(); keras.datasets.cifar100.load_data(); keras.datasets.fashion_mnist.load_data()"
