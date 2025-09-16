package net.bit41.codegenerator.codegenerator;

import net.bit41.blockdata.blockdata.BlockCode;

public class ResultCodeGenerator extends  CodeGenerator {

    public ResultCodeGenerator(){
        super.code = new BlockCode();
        createResultCode();
    }

    @Override
    public BlockCode getCode() {
        return super.code;
    }

    private void createResultCode(){
        super.code.importCode = """
                from modules.train_api_sender import TrainApiSender
                from keras.saving import load_model
                from io import BytesIO
                import matplotlib.pyplot as plt
                import random as rd
                import numpy as np
                import base64
                
                sender = TrainApiSender()
                sender.send_test_init()
                """;
        super.code.workCode = """
                model = load_model("/app/shared/model.keras")
                
                layer_outputs = [layer.output for layer in model.layers]
                activation_model = Model(inputs=model.input, outputs=layer_outputs)
                chioce = rd.randint(0,len(x_test)-1)
                test_image = x_test[chioce:chioce+1]
                activations = activation_model.predict(test_image)
                
                images_base64 = []
                
                for layer_idx, (layer, activation) in enumerate(zip(model.layers, activations)):
                
                    buf = BytesIO()
                
                    if isinstance(layer, layers.InputLayer):
                        plt.imshow(test_image.squeeze())
                        plt.axis("off")
                        plt.savefig(buf, format="png")
                        plt.close()
                
                    elif isinstance(layer, (layers.Conv2D, layers.MaxPooling2D)):
                        feature_map = np.mean(activation[0], axis=-1)
                        plt.imshow(feature_map, cmap="viridis")
                        plt.axis("off")
                        plt.savefig(buf, format="png")
                        plt.close()
                
                    elif isinstance(layer, layers.Dense):
                        vec = activation[0]
                        if vec.shape[0] <= 20: \s
                            plt.bar(range(len(vec)), vec)
                            plt.savefig(buf, format="png")
                        else:
                            side = int(np.ceil(np.sqrt(len(vec))))
                            padded = np.zeros(side*side)
                            padded[:len(vec)] = vec
                            plt.imshow(padded.reshape(side, side), cmap="viridis", aspect="auto")
                            plt.colorbar()
                            plt.savefig(buf, format="png")
                        plt.close()
                
                    elif isinstance(layer, layers.Flatten):
                        plt.hist(activation[0], bins=30, color="skyblue")
                        plt.savefig(buf, format="png")
                        plt.close()
                
                    else:
                        plt.hist(activation.flatten(), bins=30, color="gray")
                        plt.savefig(buf, format="png")
                        plt.close()
                
                    img_b64 = base64.b64encode(buf.getvalue()).decode("ascii")
                    images_base64.append(img_b64)
                    buf.close()
                
                sender.send_test_progress(images_base64)
                sender.send_test_end()
                sender.close()
                """;
    }
}
