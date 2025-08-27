package org.alwayssuper.protocol.commons.transform.realtimev2016;

import io.github.yezhihao.protostar.annotation.Field;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 2016版车辆位置数据格式 (0x05)
 * 参考AICoding报文规则文档
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
public class VehiclePosition {
    @Field(length = 1, desc = "定位状态:bit0:GPS定位;bit1:北斗定位;其他预留;0xFE:异常;0xFF:无效")
    private int positioningStatus;
    
    @Field(length = 4, desc = "经度:精度0.000001°,偏移126°,0xFFFFFFFF无效")
    private int longitude;
    
    @Field(length = 4, desc = "纬度:精度0.000001°,偏移90°,0xFFFFFFFF无效")
    private int latitude;
}