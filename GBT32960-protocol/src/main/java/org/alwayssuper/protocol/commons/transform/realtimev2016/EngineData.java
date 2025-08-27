package org.alwayssuper.protocol.commons.transform.realtimev2016;

import io.github.yezhihao.protostar.annotation.Field;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 2016版发动机数据格式 (0x04)
 * 参考GB/T 32960.3-2016标准表13
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
public class EngineData {
    @Field(length = 1, desc = "发动机状态:0x01:启动状态;0x02:关闭状态;0xFE:异常;0xFF:无效")
    private int engineStatus;
    
    @Field(length = 2, desc = "曲轴转速:0~60000r/min,精度1r/min,0xFFFF无效")
    private int crankshaftSpeed;
    
    @Field(length = 2, desc = "燃料消耗率:0~600L/100km,精度0.01L/100km,0xFFFF无效")
    private int fuelConsumptionRate;
}