package org.alwayssuper.protocol.commons.transform.realtimev2025;

import io.github.yezhihao.protostar.annotation.Field;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 2025版超级电容器数据格式 (0x31)
 * 参考AICoding报文规则文档 - 2025版新增
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
public class SupercapacitorData {
    @Field(length = 1, desc = "超级电容管理系统号:有效值范围1~253")
    private int supercapacitorManagementSystemNo;
    
    @Field(length = 2, desc = "超级电容总电压:有效值范围0~10000(表示0V~1000V),精度0.1V,0xFFFF表示无效")
    private int totalVoltage;
    
    @Field(length = 2, desc = "超级电容总电流:有效值范围0~60000(偏移3000A,-3000A~+3000A),精度0.1A,0xFFFF表示无效")
    private int totalCurrent;
    
    // 超级电容单体总数:M个单体,有效值范围:1~65531(由supercapacitorCellVoltages的totalUnit获取)
    private int supercapacitorCellCount;
    
    @Field(totalUnit = 2, desc = "超级电容单体电压列表")
    private List<SupercapacitorCellVoltage> supercapacitorCellVoltages;
    
    // 超级电容温度探针总数:N个探针,有效值范围:1~65531(由temperatureValues的totalUnit获取)
    private int temperatureProbeCount;
    
    @Field(totalUnit = 2, desc = "探针温度值列表")
    private List<TemperatureValue> temperatureValues;
    
    @Data
    @Accessors(chain = true)
    public static class SupercapacitorCellVoltage {
        @Field(length = 2, desc = "超级电容单体电压:有效值范围0~60000(表示0V~60.000V),精度0.001V")
        private int cellVoltage;
    }
    
    @Data
    @Accessors(chain = true)
    public static class TemperatureValue {
        @Field(length = 1, desc = "探针温度值:有效值范围0~250(偏移40℃,-40℃~+210℃),精度1℃")
        private int temperatureValue;
    }
    
    // 通过supercapacitorCellVoltages列表长度返回supercapacitorCellCount
    public int getSupercapacitorCellCount() {
        return supercapacitorCellVoltages == null ? 0 : supercapacitorCellVoltages.size();
    }
    
    // 通过temperatureValues列表长度返回temperatureProbeCount
    public int getTemperatureProbeCount() {
        return temperatureValues == null ? 0 : temperatureValues.size();
    }
}