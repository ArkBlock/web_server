package net.bit41.blockintellisense.modelerror;

import net.bit41.blockintellisense.ModelErrorType;


public class ValueError extends ModelError{

    public ValueError(int blockid , int line, String msg){
        super(ModelErrorType.ValueError , blockid, line, msg);
    }
}