package org.alwayssuper.protocol.commons.transform.realtimev2025.enums;

/**
 * 驱动电机状态枚举 (驱动电机数据 0x02)
 * 基于 GB/T 32960.3-2025 标准
 * @author alwaysSuper
 */
public enum DriveMotorStatus {
    POWER_CONSUMPTION(0x01, "耗电"),
    POWER_GENERATION(0x02, "发电"),
    OFF(0x03, "关闭"),
    READY(0x04, "准备"),
    ABNORMAL(0xFE, "异常"),
    INVALID(0xFF, "无效");

    private final int code;
    private final String description;

    DriveMotorStatus(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static DriveMotorStatus fromCode(int code) {
        for (DriveMotorStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return INVALID;
    }

    @Override
    public String toString() {
        return String.format("DriveMotorStatus{code=0x%02X, description='%s'}", code, description);
    }
}