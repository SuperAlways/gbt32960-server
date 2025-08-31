package org.alwayssuper.protocol.commons.transform.realtimev2016.enums;

/**
 * DC-DC状态枚举 (整车数据 0x01)
 * 基于 GB/T 32960.3-2016 标准
 * @author alwaysSuper
 */
public enum DcDcStatus {
    WORKING(0x01, "工作状态"),
    DISCONNECTED(0x02, "断开状态"),
    ABNORMAL(0xFE, "异常"),
    INVALID(0xFF, "无效");

    private final int code;
    private final String description;

    DcDcStatus(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static DcDcStatus fromCode(int code) {
        for (DcDcStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return INVALID;
    }

    @Override
    public String toString() {
        return String.format("DcDcStatus{code=0x%02X, description='%s'}", code, description);
    }
}