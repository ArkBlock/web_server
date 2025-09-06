package net.bit41.blockgenerator.pythonjson;

import net.bit41.blockgenerator.modeldto.LayerConfig;
import net.bit41.blockgenerator.modeldto.LayerType;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static net.bit41.blockgenerator.CodeParse.parseArgs;

public class LayerParse {
    public static LayerConfig parseLayer(String line, int id) {
        Pattern p;
        Matcher m;
        LayerConfig layerConfig = new LayerConfig();

        /*if (line.contains("layers.Input")) {
            p = Pattern.compile("input_layer = layers\\.Input\\(shape=\\(28,28,1\\)\\)");
            m = p.matcher(line);
            if (m.find()) {
                LayerType type = LayerType.valueOf("Input");
                String args = String.valueOf("shape=\\(28,28,1\\)");
                Map<String, Object> options = parseArgs(args);
                layerConfig.id = id;
                layerConfig.type = type;
                layerConfig.options = options;
                return layerConfig;
            }
        } else*/
        if (line.contains("(input_layer)")) {
            p = Pattern.compile("data=layers\\.(\\w+)\\((.*)\\)\\(input_layer\\)");
            m = p.matcher(line);
            if (m.find()) {
                LayerType type = LayerType.valueOf(m.group(1));
                String args = m.group(2);
                Map<String, Object> options = parseArgs(args);
                layerConfig.id = id;
                layerConfig.type = type;
                layerConfig.options = options;
                return layerConfig;
            }
        } else if (line.contains("layers.") && !line.contains("layers.Input") && !line.startsWith("output_layer")) {
            p = Pattern.compile("data=layers\\.(\\w+)\\((.*)\\)\\(data\\)");
            m = p.matcher(line);
            if (m.find()) {
                LayerType type = LayerType.valueOf(m.group(1));
                String args = m.group(2);
                Map<String, Object> options = parseArgs(args);
                layerConfig.id = id;
                layerConfig.type = type;
                layerConfig.options = options;
                return layerConfig;
            }
            /// ///////////////////////////////////////////////////////////////////////
        } else if (line.startsWith("output_layer")) {
            p = Pattern.compile("output_layer=layers\\.(\\w+)\\((.*?)\\)\\(data\\)");
            m = p.matcher(line);
            if (m.find()) {
                LayerType type = LayerType.valueOf(m.group(1));
                String args = m.group(2);
                Map<String, Object> options = parseArgs(args);

                layerConfig.id = id;
                layerConfig.type = type;
                layerConfig.options = options;
                return layerConfig;
            }
        }
        return layerConfig;
    }

}
