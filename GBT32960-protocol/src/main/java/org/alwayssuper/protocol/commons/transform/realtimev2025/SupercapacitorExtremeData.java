package org.alwayssuper.protocol.commons.transform.realtimev2025;

import io.github.yezhihao.protostar.annotation.Field;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 2025版超级电容器极值数据格式 (0x32)
 * 参考GB/T 32960.3-2025标准表26
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
public class SupercapacitorExtremeData {
    @Field(length = 1, desc = "最高电压管理系统号:有效值范围1~253")
    private int maxVoltageSystemNo;
    
    @Field(length = 2, desc = "最高电压超级电容单体代号:有效值范围1~65531")
    private int maxVoltageCellNo;
    
    @Field(length = 2, desc = "超级电容单体电压最高值:有效值范围0~60000(表示0V~60.000V),精度0.001V")
    private int maxVoltageValue;
    
    @Field(length = 1, desc = "最低电压管理系统号:有效值范围1~253")
    private int minVoltageSystemNo;
    
    @Field(length = 2, desc = "最低电压超级电容单体代号:有效值范围1~65531")
    private int minVoltageCellNo;
    
    @Field(length = 2, desc = "超级电容单体电压最低值:有效值范围0~60000(表示0V~60.000V),精度0.001V")
    private int minVoltageValue;
    
    @Field(length = 1, desc = "最高温度管理系统号:有效值范围1~253")
    private int maxTemperatureSystemNo;
    
    @Field(length = 2, desc = "最高温度探针代号:有效值范围1~65531")
    private int maxTemperatureProbeNo;
    
    @Field(length = 1, desc = "最高温度值:有效值范围0~250(偏移40℃,-40℃~+210℃),精度1℃")
    private int maxTemperatureValue;
    
    @Field(length = 1, desc = "最低温度管理系统号:有效值范围1~253")
    private int minTemperatureSystemNo;
    
    @Field(length = 2, desc = "最低温度探针代号:有效值范围1~65531")
    private int minTemperatureProbeNo;
    
    @Field(length = 1, desc = "最低温度值:有效值范围0~250(偏移40℃,-40℃~+210℃),精度1℃")
    private int minTemperatureValue;
}