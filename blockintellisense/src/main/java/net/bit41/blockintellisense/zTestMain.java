package net.bit41.blockintellisense;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.bit41.blockdata.modeldto.ModelConfig;

public class zTestMain {

    public static void main(String[] args) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            ModelConfig modelConfig = objectMapper.readValue("""
                   {
                     "version": 1,
                     "inputs": [
                       {
                         "id": 1,
                         "type": "custom",
                         "options": { "custom_id": "5c75fe0b-3f54-4edf-b0ac-1e13cb17a6bd" },
                         "next_ids": [2],
                         "image_size": [300, 300, 3]
                       }
                     ],
                     "layers": [
                       {
                         "id": 2,
                         "type": "conv_3d",
                         "options": {
                           "filters": 32,
                           "kernel_size": [3, 3, 3],
                           "strides": [1, 1, 1],
                           "padding": "valid",
                           "activation": "relu"
                         },
                         "next_ids": []
                       }
                     ],
                     "compile": {
                       "optimizer": { "type": "adam", "learning_rate": 0.001 },
                       "loss": "sparse_categorical_crossentropy",
                       "metrics": ["accuracy"]
                     },
                     "fit": { "epochs": 10, "batch_size": 128 }
                   }
                   """, ModelConfig.class);
            String pythonCode =
            """
            from keras.utils import image_dataset_from_directory
            import numpy as np
            import cv2
            import os
            from keras.models import Model
            from keras.optimizers import Adam
            from keras import layers
            train_image_dir = "/app/datasets/1/train"
            test_image_dir = "/app/datasets/1/test"
            
            filenames = os.listdir(train_image_dir)
            filename = filenames[0]
            imagenames = os.listdir(train_image_dir +'/'+ filename)
            imagename = imagenames[0]
            image_path = os.path.join(train_image_dir, filename , imagename)
            image = cv2.imread(image_path)
            height, width, channels = image.shape
            
            train_ds = image_dataset_from_directory(
                "/app/datasets/1/train",
                image_size=(height, width),
                batch_size=64,
                labels="inferred")
            test_ds = image_dataset_from_directory(
                "/app/datasets/1/test",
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
            output_layer = layers.AveragePooling3D(pool_size=(3000,3000,3000) , strides=(2,2,2) , padding="valid")(input_layer)
            optimizer = Adam(learning_rate=0.001000)
            model = Model(inputs = input_layer , outputs = output_layer)
            model.compile(
                optimizer=optimizer,
                loss="sparse_categorical_crossentropy",
                metrics=["accuracy"]
            )
            model.fit(train_data ,train_label ,epochs=10 , batch_size=128, validation_split=0.2)
            """;
            ErrorManager em = new ErrorManager(modelConfig, pythonCode);
            ModelErrors msg = em.errorCheck();
            System.out.println(msg);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
