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
				
				valid_exts = [".jpg", ".jpeg", ".png", ".bmp", ".jpeg", ".jpg", ".JPEG", ".JPG"]
				
				filenames = [f for f in os.listdir(train_image_dir) if os.path.isdir(os.path.join(train_image_dir, f))]
				filename = filenames[0]
				image_folder = os.path.join(train_image_dir, filename, "images")
				imagenames = [f for f in os.listdir(image_folder) if os.path.splitext(f)[1].lower() in [ext.lower() for ext in valid_exts]]
				imagename = imagenames[0]
				image_path = os.path.join(image_folder, imagename)
				print("image_path:", image_path)
				image = cv2.imread(image_path)
				if image is None:
				\tprint("이미지를 읽을 수 없습니다:", image_path)
				\texit()
				height, width, channels = image.shape
				
				train_ds = image_dataset_from_directory(
				\ttrain_image_dir,
				\timage_size=(height, width),
				\tbatch_size=64,
				\tlabels="inferred")
				
				val_size = int(len(train_ds) * 0.2)
				train_size = len(train_ds) - val_size
				train_ds_split = train_ds.take(train_size)
				val_ds = train_ds.skip(train_size)
				
				X_train = []
				y_train = []
				X_val = []
				y_val = []
				
				for images, labels in train_ds_split:
				\tX_train.append(images.numpy())
				\ty_train.append(labels.numpy())
				
				for images, labels in val_ds:
				\tX_val.append(images.numpy())
				\ty_val.append(labels.numpy())
				
				X_train = np.concatenate(X_train, axis=0)
				y_train = np.concatenate(y_train, axis=0)
				
				X_val = np.concatenate(X_val, axis=0)
				y_val = np.concatenate(y_val, axis=0)
				
				X_train = X_train / 255.0
				X_val = X_val / 255.0
				
				input_layer = layers.Input(shape=(height, width, channels))
				""" , inputId, inputId);
	}
}
