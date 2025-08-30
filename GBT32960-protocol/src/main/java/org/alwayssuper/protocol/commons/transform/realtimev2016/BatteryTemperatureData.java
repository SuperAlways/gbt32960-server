package org.alwayssuper.protocol.commons.transform.realtimev2016;

import org.alwayssuper.protostar.annotation.Field;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 2016版可充电储能装置温度数据格式 (0x09)
 * 参考GBT32960协议和ReportDecoder解析规则
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
public class BatteryTemperatureData {
    
    @Field(totalUnit = 1, desc = "可充电储能装置子系统列表")
    private List<ChargeableSubsystemTemperature> subsystemList;

    @ToString
    @Data
    @Accessors(chain = true)
    public static class ChargeableSubsystemTemperature {
        
        @Field(length = 1, desc = "可充电储能子系统号:1~250")
        private int subsystemNumber;
        
        @Field(totalUnit = 2, desc = "可充电储能装置温度探针列表")
        private List<ProbeTemperature> probeTemperatureList;
    }
    
    @ToString
    @Data
    @Accessors(chain = true)
    public static class ProbeTemperature {
        
        @Field(length = 1, desc = "可充电储能装置温度探针温度值:-40℃~210℃,偏移40℃")
        private int temperature;
    }
    
    // 通过subsystemList列表长度返回子系统数量
    public int getSubsystemCount() {
        return subsystemList == null ? 0 : subsystemList.size();
    }
}