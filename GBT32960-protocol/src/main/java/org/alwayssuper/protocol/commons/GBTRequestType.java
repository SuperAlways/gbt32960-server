package org.alwayssuper.protocol.commons;

/**
 * GBT32960-2025 协议命令标识类型
 * @author alwaysSuper
 */
public interface GBTRequestType {
    int 车辆登入 = 0x01;
    int 实时信息上报 = 0x02;
    int 补发信息上报 = 0x03;
    int 车辆登出 = 0x04;
    int 平台登入 = 0x05;
    int 平台登出 = 0x06;
    int 上行终端数据预留 = 0x07 - 0x0A;
    int 数据单元加密密钥交换 = 0x0B;
    int 上行数据系统预留 = 0x0C - 0x7F;
    int 终端数据预留 = 0x80 - 0x82;
    int 下行数据系统预留 = 0x83 - 0xBF;
    int 平台交换自定义数据 = 0xC0 - 0xFE;

    //为实现该架构的应答下发，不在32960协议中存在
    int 应答标识 = 0xFF;

}
