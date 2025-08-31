package org.alwayssuper.protocol.commons.transform.realtimev2016.enums;

/**
 * 发动机状态枚举 (发动机数据 0x04)
 * 基于 GB/T 32960.3-2016 标准
 * @author alwaysSuper
 */
public enum EngineStatus {
    STARTED(0x01, "启动状态"),
    CLOSED(0x02, "关闭状态"),
    ABNORMAL(0xFE, "异常"),
    INVALID(0xFF, "无效");

    private final int code;
    private final String description;

    EngineStatus(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static EngineStatus fromCode(int code) {
        for (EngineStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return INVALID;
    }

    @Override
    public String toString() {
        return String.format("EngineStatus{code=0x%02X, description='%s'}", code, description);
    }
}