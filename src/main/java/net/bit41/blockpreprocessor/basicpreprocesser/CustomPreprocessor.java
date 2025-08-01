package net.bit41.blockpreprocessor.basicpreprocesser;

import net.bit41.blockdata.modeldto.InputConfig;

import java.util.List;

public class CustomPreprocessor extends Preprocesser {

	int inputId;
	public CustomPreprocessor(int inputId){
		this.inputId = inputId;
		preprocessing();
	}

	@Override
	void preprocessing() {
		super.blockCode.importCode = """
				from keras.utils import image_dataset_from_directory
				import numpy as np
				import cv2
				import os
				""";
		super.blockCode.workCode = String.format("""
				train_image_dir = "/app/datasets/%d/train"
				test_image_dir = "/app/datasets/%d/test"
				
				filenames = os.listdir(train_image_dir)
				filename = filenames[0]
				imagenames = os.listdir(train_image_dir +'/'+ filename)
				imagename = imagenames[0]
				image_path = os.path.join(train_image_dir, filename , imagename)
				image = cv2.imread(image_path)
				height, width, channels = image.shape
				
				train_ds = image_dataset_from_directory(
				    "/app/datasets/%d/train",
				    image_size=(height, width),
				    batch_size=64,
				    labels="inferred")
				test_ds = image_dataset_from_directory(
				    "/app/datasets/%d/test",
				    image_size=(height, width),
				    labels="inferred")
				
				X_train = []
				y_train = []
				X_test = []
				y_test = []
				
				for images, labels in train_ds:
				    X_train.append(images.numpy())
				    y_train.append(labels.numpy())
				for images, labels in test_ds:
				    X_test.append(images.numpy())
				    y_test.append(labels.numpy())
				
				train_data = np.concatenate(X_train, axis=0)
				train_label = np.concatenate(y_train, axis=0)
				
				test_data = np.concatenate(X_test, axis=0)
				test_label = np.concatenate(y_test, axis=0)
				
				input_layer = layers.Input(shape=(height, width, channels))
				""" , inputId, inputId, inputId, inputId);
	}
}
