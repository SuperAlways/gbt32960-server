package org.alwayssuper.protocol.commons.transform.realtimev2025;

import io.github.yezhihao.protostar.annotation.Field;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 2025版燃料电池发动机及车载氢系统数据格式 (0x03)
 * 参考GB/T 32960.3-2025标准表17
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
public class FuelCellEngineData {
    @Field(length = 2, desc = "车载氢系统中最高温度:有效值范围0~250(偏移量40℃)")
    private int maxTemperatureInHydrogenSystem;
    
    @Field(length = 1, desc = "车载氢系统中最高温度探针代号:有效值范围1~253")
    private int maxTemperatureProbeNo;
    
    @Field(length = 2, desc = "氢气最高浓度:有效值范围0~60000(表示体积分数0%~6%)")
    private int maxHydrogenConcentration;
    
    @Field(length = 1, desc = "氢气最高浓度传感器代号:有效值范围1~253")
    private int maxHydrogenConcentrationSensorNo;
    
    @Field(length = 2, desc = "氢气最高压力:有效值范围0~1000(表示0MPa~100MPa)")
    private int maxHydrogenPressure;
    
    @Field(length = 1, desc = "氢气最高压力传感器代号:有效值范围1~253")
    private int maxHydrogenPressureSensorNo;
    
    @Field(length = 1, desc = "高压DC/DC状态:0x01:工作;0x02:断开")
    private int highVoltageDcDcStatus;
    
    @Field(length = 1, desc = "剩余氢量百分比:有效值范围0~100(表示0%~100%)")
    private int remainingHydrogenPercentage;
    
    @Field(length = 1, desc = "高压DC/DC控制器温度:0~250(偏移量40℃)")
    private int dcDcControllerTemperature;
}