package org.alwayssuper.protocol.commons.transform.realtimev2025.enums;

/**
 * 坐标系枚举 (车辆位置数据 0x05)
 * 基于 GB/T 32960.3-2025 标准
 * @author alwaysSuper
 */
public enum CoordinateSystem {
    WGS84(0x01, "WGS84"),
    GCJ02(0x02, "GCJ02"),
    OTHER(0x03, "其他"),
    ABNORMAL(0xFE, "异常"),
    INVALID(0xFF, "无效");

    private final int code;
    private final String description;

    CoordinateSystem(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static CoordinateSystem fromCode(int code) {
        for (CoordinateSystem system : values()) {
            if (system.code == code) {
                return system;
            }
        }
        return INVALID;
    }

    @Override
    public String toString() {
        return String.format("CoordinateSystem{code=0x%02X, description='%s'}", code, description);
    }
}