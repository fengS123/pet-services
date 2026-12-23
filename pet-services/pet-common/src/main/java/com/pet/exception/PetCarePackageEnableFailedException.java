package com.pet.exception;

/**
 * 套餐启用失败异常
 */
public class PetCarePackageEnableFailedException extends BaseException {

    public PetCarePackageEnableFailedException(){}

    public PetCarePackageEnableFailedException(String msg){
        super(msg);
    }
}
