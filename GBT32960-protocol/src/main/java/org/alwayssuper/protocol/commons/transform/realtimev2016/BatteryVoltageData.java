package org.alwayssuper.protocol.commons.transform.realtimev2016;

import org.alwayssuper.protostar.annotation.Field;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 2016版可充电储能装置电压数据格式 (0x08)
 * 参考GBT32960协议和ReportDecoder解析规则
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
public class BatteryVoltageData {
    
    @Field(totalUnit = 1, desc = "可充电储能装置子系统列表")
    private List<ChargeableSubsystemElectric> subsystemList;

    @ToString
    @Data
    @Accessors(chain = true)
    public static class ChargeableSubsystemElectric {
        
        @Field(length = 1, desc = "可充电储能子系统号:1~250")
        private int subsystemNumber;
        
        @Field(length = 2, desc = "可充电储能装置电压:0~5000V,精度0.1V")
        private int voltage;
        
        @Field(length = 2, desc = "可充电储能装置电流:-1000A~+1000A,精度0.1A,偏移1000A")
        private int current;
        
        @Field(length = 2, desc = "单体蓄电池总数:1~65531")
        private int batteryTotalCount;
        
        @Field(length = 2, desc = "本帧起始蓄电池序号:1~65531")
        private int frameStartBatterySeq;
        
        @Field(totalUnit = 1, desc = "单体蓄电池电压列表")
        private List<BatteryVoltage> batteryVoltageList;
    }
    
    @ToString
    @Data
    @Accessors(chain = true)
    public static class BatteryVoltage {
        
        @Field(length = 2, desc = "单体蓄电池电压:0~15V,精度0.001V")
        private int voltage;
    }
    
    // 通过subsystemList列表长度返回子系统数量
    public int getSubsystemCount() {
        return subsystemList == null ? 0 : subsystemList.size();
    }
}