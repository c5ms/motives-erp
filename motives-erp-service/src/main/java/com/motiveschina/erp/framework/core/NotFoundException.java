package com.motiveschina.erp.framework.core;
// TODO 用 BusinessException 代替 NotFoundException
@Deprecated
public class NotFoundException extends RuntimeException {

    private NotFoundException(String message) {
        super(message);
    }

    public static NotFoundException empty() {
        return new NotFoundException("没有找到必须的数据");
    }

    public static NotFoundException of(String message) {
        return new NotFoundException(message);
    }

}
