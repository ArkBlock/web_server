package net.bit41.blockgenerator;


import net.bit41.blockgenerator.pythonjson.ModelParse;

public class Main {
    public static void main(String[] args){
        String PythonData = """
                from keras.models import Model
                from keras.datasets import mnist
                from keras import layers
                from sklearn.model_selection import train_test_split
                
                (train_data, train_label), (test_data , test_label) = mnist.load_data()
                
                input_layer = layers.Input(shape=(28,28,1))
                
                data = layers.Conv2D(filters=32,kernel_size=(3,3),activation="relu")(input_layer)
                data = layers.Conv2D(filters=32,kernel_size=(3,3),activation="relu")(data)
                data = layers.MaxPooling2D(pool_size=(2,2))(data)
                data = layers.Flatten()(data)
                output_layer = layers.Dense(units=10,activation="softmax")(data)
                
                model = Model(inputs = input_layer, outputs = output_layer)
                
                model.compile(optimizer="adam", loss="sparse_categorical_crossentropy", metrics=["accuracy"])
                
                train_data , train_data_val = train_test_split(train_data , test_size=0.2 , random_state=42)
                train_label , train_label_val = train_test_split(train_label , test_size=0.2 , random_state=42)
                
                history = model.fit(train_data, train_label ,epochs=10, batch_size=128, validation_data=(train_data_val,train_label_val))
                
                history_dict = history.history
                loss = history_dict["loss"]
                val_loss = history_dict["val_loss"]
                acc = history_dict["accuracy"]
                val_acc = history_dict["val_accuracy"]
                """;

        ModelParse modelParse = new ModelParse();
        modelParse.ConverterMake(PythonData);
    }
}
