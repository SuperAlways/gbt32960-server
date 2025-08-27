package org.alwayssuper.protocol.commons.transform.realtimev2025;

import io.github.yezhihao.protostar.annotation.Field;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 2025版动力蓄电池最小并联单元电压数据 (0x07)
 * 参考GB/T 32960.3-2025标准表17
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
public class BatteryPackVoltageData {

    // 动力蓄电池包个数:1~253个动力蓄电池包个数(由batteryPackVoltageInfos的totalUnit获取)
    private int batteryPackCount;
    
    @Field(totalUnit = 1, desc = "动力蓄电池最小并联单元电压信息列表")
    private List<BatteryPackVoltageInfo> batteryPackVoltageInfos;
    
    @ToString
    @Data
    @Accessors(chain = true)
    public static class BatteryPackVoltageInfo {
        @Field(length = 1, desc = "动力蓄电池包号:有效值范围1~50,0xFE表示异常,0xFF表示无效")
        private int batteryPackId;
        
        @Field(length = 2, desc = "动力蓄电池包电压:有效值范围0~60000(表示0V~6000V),精度0.1V,0xFFFE表示异常,0xFFFF表示无效")
        private int batteryPackVoltage;
        
        @Field(length = 2, desc = "动力蓄电池包电流:有效值范围0~60000(偏移量3000A,表示-3000A~+3000A),精度0.1A,0xFFFE表示异常,0xFFFF表示无效")
        private int batteryPackCurrent;
        // 最小并联单元总数:N 个最小并联单元,有效值范围:1~65531。“0xFF,0xFE”表示异常;“0xFF,0xFF”表示无效(由parallelUnitVoltages的totalUnit获取)
        private int parallelUnitCount;
        
        @Field(totalUnit = 2, desc = "本帧最小并联单元电压:有效值范围0~60000(表示0V~60.000V),精度0.001V")
        private List<ParallelUnitVoltage> parallelUnitVoltages;
    }
    
    @ToString
    @Data
    @Accessors(chain = true)
    public static class ParallelUnitVoltage {
        @Field(length = 2, desc = "最小并联单元电压:有效值范围0~60000(表示0V~60.000V),精度0.001V,0xFFFE表示异常,0xFFFF表示无效")
        private int parallelUnitVoltage;
    }
    
    // 获取电池包个数
    public int getBatteryPackCount() {
        return batteryPackVoltageInfos == null ? 0 : batteryPackVoltageInfos.size();
    }
}