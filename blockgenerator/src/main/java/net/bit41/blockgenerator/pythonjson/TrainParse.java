package net.bit41.blockgenerator.pythonjson;

import net.bit41.blockgenerator.modeldto.TrainConfig;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TrainParse {
    public static TrainConfig parseFit(String line) {

        TrainConfig train = new TrainConfig();
        //p = Pattern.compile("history = model\\.fit\\(train_data,train_label,epochs=\"(.*?)\",batch_size=\"(.*?)\",validation_data=\\(train_data_val, train_label_val\\)\\)");
        Pattern p = Pattern.compile(
                "history=model\\.fit\\(train_data,train_label,epochs=(\\d+),batch_size=(\\d+),validation_data=\\(train_data_val,train_label_val\\)\\)");

        Matcher m = p.matcher(line);
        if (m.find()) {
            train.epochs = Integer.parseInt(m.group(1));
            train.batch_size = Integer.parseInt(m.group(2));
            return train;
        }
        return train;
    }
}
