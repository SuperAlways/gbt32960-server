package org.alwayssuper.protocol.commons.transform;

/**
 * @author alwaysSuper
 */
public interface RealTimeTypeV2025 {
    int 整车数据 = 0x01;
    int 驱动电机数据 = 0x02;
    int 燃料电池发动机及车载氢系统数据 = 0x03;
    int 发动机数据 = 0x04;
    int 车辆位置数据 = 0x05;
    int 报警数据 = 0x06;
    int 动力蓄电池最小并联单元电压数据 = 0x07;
    int 动力蓄电池温度数据 = 0x08;
    int 平台交换协议自定义数据 = 0x09 - 0x2F;
    int 燃料电池电堆数据 = 0x30;
    int 超级电容器数据 = 0x31;
    int 超级电容器极值数据 = 0x32;
    int 预留 = 0x33 - 0x7F;
    int 用户自定义 = 0x80 - 0xFE;
    int 签名数据开始标识 = 0xFF;
}
