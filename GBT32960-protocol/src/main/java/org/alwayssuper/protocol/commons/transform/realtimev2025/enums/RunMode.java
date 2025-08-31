package org.alwayssuper.protocol.commons.transform.realtimev2025.enums;

/**
 * 运行模式枚举 (整车数据 0x01)
 * 基于 GB/T 32960.3-2025 标准
 * @author alwaysSuper
 */
public enum RunMode {
    PURE_ELECTRIC(0x01, "纯电"),
    HYBRID(0x02, "混动"),
    FUEL(0x03, "燃油"),
    ABNORMAL(0xFE, "异常"),
    INVALID(0xFF, "无效");

    private final int code;
    private final String description;

    RunMode(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static RunMode fromCode(int code) {
        for (RunMode mode : values()) {
            if (mode.code == code) {
                return mode;
            }
        }
        return INVALID;
    }

    @Override
    public String toString() {
        return String.format("RunMode{code=0x%02X, description='%s'}", code, description);
    }
}