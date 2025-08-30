package org.alwayssuper.protocol.commons.transform;

/**
 * 信息类型标志
 * @author alwaysSuper
 */
public interface RealTimeTypeV2016 {
    int 整车数据 = 0x01;
    int 驱动电机数据 = 0x02;
    int 燃料电池数据 = 0x03;
    int 发动机数据 = 0x04;
    int 车辆位置数据 = 0x05;
    int 极值数据 = 0x06;
    int 报警数据 = 0x07;
    int 可充电储能装置电压数据 = 0x08;
    int 可充电储能装置温度数据 = 0x09;
    int 平台交换协议自定义数据 = 0x0A - 0x2F;
    int 预留 = 0x30 - 0x7F;
    int 用户自定义 = 0x80 - 0xFE;
}
