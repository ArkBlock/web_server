package net.bit41.blockintellisense.modelerrorv2.modelerror;

import net.bit41.blockintellisense.modelerrorv2.ModelErrorType;


public class ValueError extends ModelError{

    public ValueError(int blockid , String msg){
        super(ModelErrorType.ValueError , blockid, msg);
    }
}