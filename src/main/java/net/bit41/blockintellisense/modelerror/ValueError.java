package net.bit41.blockintellisense.modelerror;

import net.bit41.blockintellisense.ModelErrorType;


public class ValueError extends ModelError{

    public ValueError(int blockid , String msg){
        super(ModelErrorType.ValueError , blockid, msg);
    }
}