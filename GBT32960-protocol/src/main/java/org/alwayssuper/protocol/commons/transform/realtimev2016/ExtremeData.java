package org.alwayssuper.protocol.commons.transform.realtimev2016;

import io.github.yezhihao.protostar.annotation.Field;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 2016版极值数据格式 (0x06)
 * 参考AICoding报文规则文档
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
public class ExtremeData {
    @Field(length = 1, desc = "最高电压电池子系统号:1~250,0xFE异常,0xFF无效")
    private int maxVoltageBatterySubsystemNo;
    
    @Field(length = 1, desc = "最高电压电池单体代号:1~252,0xFE异常,0xFF无效")
    private int maxVoltageBatteryCellNo;
    
    @Field(length = 2, desc = "电池单体电压最高值:0~15000(0~15V),精度0.001V,0xFFFF无效")
    private int maxBatteryCellVoltage;
    
    @Field(length = 1, desc = "最低电压电池子系统号:1~250,0xFE异常,0xFF无效")
    private int minVoltageBatterySubsystemNo;
    
    @Field(length = 1, desc = "最低电压电池单体代号:1~252,0xFE异常,0xFF无效")
    private int minVoltageBatteryCellNo;
    
    @Field(length = 2, desc = "电池单体电压最低值:0~15000(0~15V),精度0.001V,0xFFFF无效")
    private int minBatteryCellVoltage;
    
    @Field(length = 1, desc = "最高温度子系统号:1~250,0xFE异常,0xFF无效")
    private int maxTempSubsystemNo;
    
    @Field(length = 1, desc = "最高温度探针序号:1~252,0xFE异常,0xFF无效")
    private int maxTempProbeNo;
    
    @Field(length = 1, desc = "最高温度值:-40~210℃,偏移40℃,0xFF无效")
    private int maxTemperature;
    
    @Field(length = 1, desc = "最低温度子系统号:1~250,0xFE异常,0xFF无效")
    private int minTempSubsystemNo;
    
    @Field(length = 1, desc = "最低温度探针序号:1~252,0xFE异常,0xFF无效")
    private int minTempProbeNo;
    
    @Field(length = 1, desc = "最低温度值:-40~210℃,偏移40℃,0xFF无效")
    private int minTemperature;
}