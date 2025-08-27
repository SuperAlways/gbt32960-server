package org.alwayssuper.protocol.commons.transform.realtimev2025;

import io.github.yezhihao.protostar.annotation.Field;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 2025版燃料电池电堆数据格式 (0x30)
 * 参考GB/T 32960.3-2025标准表18-19
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
public class FuelCellStackData {
    // 燃料电池电堆个数:1~253个燃料电池电堆个数(由fuelCellStackList的totalUnit获取)
    private int fuelCellStackCount;
    
    @Field(totalUnit = 1, desc = "燃料电池电堆信息表")
    private List<FuelCellStackInfo> fuelCellStackList;
    
    @ToString
    @Data
    @Accessors(chain = true)
    public static class FuelCellStackInfo {
        @Field(length = 1, desc = "燃料电池电堆序号:有效值范围1~253")
        private int stackSequence;
        
        @Field(length = 2, desc = "燃料电池电堆电压:有效值范围0~20000(表示0V~2000V),精度0.1V")
        private int stackVoltage;
        
        @Field(length = 2, desc = "燃料电池电堆电流:有效值范围0~20000(表示0A~2000A),精度0.1A")
        private int stackCurrent;
        
        @Field(length = 2, desc = "氢气入口压力:有效值范围0~5000(偏移100kPa,-100~400kPa),精度0.1kPa")
        private int hydrogenInletPressure;
        
        @Field(length = 2, desc = "空气入口压力:有效值范围0~5000(偏移100kPa,-100~400kPa),精度0.1kPa")
        private int airInletPressure;
        
        @Field(length = 1, desc = "空气入口温度:有效值范围0~250(偏移40℃,-40℃~+210℃),精度1℃")
        private int airInletTemperature;
        
        // 冷却水出水口温度探针总数:N个温度探针,有效值范围:0~65531(由coolantOutletTemperatures的totalUnit获取)
        private int coolantOutletTemperatureProbeCount;
        
        @Field(totalUnit = 2, desc = "冷却水出水口温度列表")
        private List<CoolantOutletTemperature> coolantOutletTemperatures;

        // 通过coolantOutletTemperatures列表长度返回coolantOutletTemperatureProbeCount
        public int getCoolantOutletTemperatureProbeCount() {
            return coolantOutletTemperatures == null ? 0 : coolantOutletTemperatures.size();
        }
    }
    
    @Data
    @Accessors(chain = true)
    public static class CoolantOutletTemperature {
        @Field(length = 1, desc = "冷却水出水口温度:有效值范围0~250(偏移40℃,-40℃~+210℃),精度1℃")
        private int temperature;

    }
    
    // 通过fuelCellStackList列表长度返回fuelCellStackCount
    public int getFuelCellStackCount() {
        return fuelCellStackList == null ? 0 : fuelCellStackList.size();
    }
}