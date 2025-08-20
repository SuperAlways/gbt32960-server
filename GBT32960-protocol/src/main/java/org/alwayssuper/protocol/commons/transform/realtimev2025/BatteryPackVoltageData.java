package org.alwayssuper.protocol.commons.transform.realtimev2025;

import io.github.yezhihao.protostar.annotation.Field;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 动力蓄电池最小并联单元电压数据
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
public class BatteryPackVoltageData {
    @Field(totalUnit = 1, desc = "动力蓄电池最小并联单元电压信息列表（由totalUnit判定的前一个字节确定动力蓄电池包个数）：按动力蓄电池电池包序号依次排列")
    private List<BatteryPackVoltageInfo> batteryPackVoltageInfos;
    @ToString
    @Data
    @Accessors(chain = true)
    public static class BatteryPackVoltageInfo {
        @Field(length = 1, desc = "车辆状态动力蓄电池包号:有效值范围:1~50。“0xFE”表示异常;“0xFF”表示无效")
        private int batteryPackId;
        @Field(length = 2, desc = "动力蓄电池包电压:有效值范 围:0~60000(表 示 0 V~6000 V),最 小 计 量 单 元:0.1V,“0xFF,0xFE”表示异常,“0xFF,0xFF”表示无效")
        private int batteryPackVoltage;
        @Field(length = 2, desc = "动力蓄电池包电流:有效值范围:0~60000(数值偏移量3000A,表示-3000A~+3000A),最 小 计 量 单 元:0.1 A。“0xFF,0xFE”表 示 异 常;0xFF,0xFF”表示无效")
        private int batteryPackCurrent;
        @Field(totalUnit = 2, desc = "本帧最小并联单元电压（由totalUnit判定的前两个字节确定并联单元电压数量）：有效值范围:0~60000(表 示 0 V~60.000 V),最 小 计 量 单 元:0.001V,最小并联单元电压个数等于本帧最小并联单元总数 N。0xFF,0xFE”表示异常,“0xFF,0xFF”表示无效")
        private List<ParallelUnitVoltage> parallelUnitVoltages;
    }
    @ToString
    @Data
    @Accessors(chain = true)
    public static class ParallelUnitVoltage{
        @Field(length = 2, desc = "最小并联单元电压:有效值范围:0~60000(表 示 0 V~60.000 V),最 小 计 量 单 元:0.001V,“0xFF,0xFE”表示异常,“0xFF,0xFF”表示无效")
        private int parallelUnitVoltage;
    }
}
