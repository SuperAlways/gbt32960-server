package org.alwayssuper.protocol.commons.transform.realtimev2016;

import io.github.yezhihao.protostar.annotation.Field;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 2016版燃料电池数据格式 (0x03)
 * 参考GB/T 32960.3-2016标准表12
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
public class FuelCellData {
    @Field(length = 2, desc = "燃料电池电压:0~2000V,精度0.1V,0xFFFF无效")
    private int voltage;
    
    @Field(length = 2, desc = "燃料电池电流:0~2000A,精度0.1A,0xFFFF无效")
    private int current;
    
    @Field(length = 2, desc = "燃料消耗率:0~600kg/100km,精度0.01kg/100km,0xFFFF无效")
    private int fuelConsumptionRate;
    
    // 燃料电池温度探针总数:有效值范围0~65531,0xFFFF无效(由temperatureValues的totalUnit获取)
    private int temperatureProbeCount;
    
    @Field(totalUnit = 2, desc = "探针温度值列表:偏移40℃,精度1℃,有效范围-40℃~+200℃")
    private List<TemperatureProbe> temperatureValues;
    
    @Field(length = 2, desc = "氢系统中最高温度:偏移40℃,精度0.1℃,有效范围-40℃~200℃,0xFFFF无效")
    private int maxTemperatureInHydrogenSystem;
    
    @Field(length = 1, desc = "氢系统中最高温度探针代号:有效范围1~252,0xFF无效")
    private int maxTemperatureProbeNo;
    
    @Field(length = 2, desc = "氢气最高浓度:0~50000mg/kg,精度1mg/kg,0xFFFF无效")
    private int maxHydrogenConcentration;
    
    @Field(length = 1, desc = "氢气最高浓度传感器代号:有效范围1~252,0xFF无效")
    private int maxHydrogenConcentrationSensorNo;
    
    @Field(length = 2, desc = "氢气最高压力:0~100MPa,精度0.1MPa,0xFFFF无效")
    private int maxHydrogenPressure;
    
    @Field(length = 1, desc = "氢气最高压力传感器代号:有效范围1~252,0xFF无效")
    private int maxHydrogenPressureSensorNo;
    
    @Field(length = 1, desc = "高压DC/DC状态:0x01:工作;0x02:断开;0xFE:异常;0xFF:无效")
    private int highVoltageDcDcStatus;
    
    // 温度探针内部类
    @ToString
    @Data
    @Accessors(chain = true)
    public static class TemperatureProbe {
        @Field(length = 1, desc = "探针温度值:偏移40℃,精度1℃,有效范围-40℃~+200℃")
        private int temperature;
    }
    
    // 通过temperatureValues列表长度返回temperatureProbeCount
    public int getTemperatureProbeCount() {
        return temperatureValues == null ? 0 : temperatureValues.size();
    }
}