package org.alwayssuper.protocol.commons;

/**
 * GBT32960-2025 协议应答标志类型
 * @author alwaysSuper
 */
public interface GBTResponseType {
    int 成功 = 0x01;
    int 其他错误 = 0x02;
    int VIN重复 = 0x03;
    int VIN不存在 = 0x04;
    int 验证错误 = 0x05;
    int 数据结构错误 = 0x06;
    int 解密错误 = 0x07;
    int 命令 = 0xFE;
}
