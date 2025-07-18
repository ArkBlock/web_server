package net.bit41.blockoptimizer;

import net.bit41.blockdata.modeldto.*;
import net.bit41.blockoptimizer.Tuna.*;
import net.bit41.blockdata.modelgraph.ModelGraph;
import net.bit41.codegenerator.codegenerator.NetCodeGenerator;

import java.util.ArrayList;
import java.util.List;

public class ModelOptimizerGenerator {

    ModelConfig modelConfig;
    ModelGraph modelGraph;

    public ModelOptimizerGenerator(ModelConfig modelConfig){
        this.modelConfig = modelConfig;
        modelGraph = new ModelGraph(modelConfig.layers);
    }

    public List<String> createOptimizerCode(boolean isShowClient) {
        List<String> blockCodes = new ArrayList<>();

        CompileConfig compileConfig = modelConfig.compile;
        NetCodeGenerator netCode = new NetCodeGenerator(isShowClient);

        OptimizerValueGenerator optimizerValue = new OptimizerValueGenerator();

        CompileOptimizerGenerator compileCode = new CompileOptimizerGenerator(compileConfig.metrics, compileConfig.optimizer);
        TrainOptimizerGenerator fitCode = new TrainOptimizerGenerator();

        ////////////////////////////////
        boolean isAccuracy = true;
        int n_trials = 5;
        ////////////////////////////////
        StudyOptimizerGenerator studyCode = new StudyOptimizerGenerator(n_trials, isAccuracy);

        blockCodes.add(studyCode.getCode().importCode);
        blockCodes.add(compileCode.getCode().importCode);
        blockCodes.add(netCode.getCode().importCode);

        blockCodes.add(optimizerValue.getCode().workCode);

        for(int i = 0; i < modelGraph.getAllLayers().size(); i++) {

        }

        blockCodes.add(compileCode.getCode().workCode);
        blockCodes.add(fitCode.getCode().workCode);
        blockCodes.add(studyCode.getCode().workCode);
        blockCodes.add(netCode.getCode().workCode);

        return blockCodes;
    }
}
