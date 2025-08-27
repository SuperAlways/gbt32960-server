package org.alwayssuper.protocol.commons.transform.realtimev2016;

import io.github.yezhihao.protostar.annotation.Field;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 2016版整车数据格式 (0x01)
 * 参考AICoding报文规则文档
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
public class Vehicle {
    @Field(length = 1, desc = "车辆状态:0x01:启动;0x02:熄火;0x03:其他;0xFE:异常;0xFF:无效")
    private int vehicleStatus;
    
    @Field(length = 1, desc = "充电状态:0x01:停车充电;0x02:行驶充电;0x03:未充电;0x04:充电完成;0xFE:异常;0xFF:无效")
    private int chargingStatus;
    
    @Field(length = 1, desc = "运行模式:0x01:纯电;0x02:混动;0x03:燃油;0xFE:异常;0xFF:无效")
    private int operationMode;
    
    @Field(length = 2, desc = "车速:0~220km/h,精度0.1km/h,0xFFFF无效")
    private int speed;
    
    @Field(length = 4, desc = "累计里程:0~999999.9km,精度0.1km,0xFFFFFFFF无效")
    private int odometer;
    
    @Field(length = 2, desc = "总电压:0~1000V,精度0.1V,0xFFFF无效")
    private int totalVoltage;
    
    @Field(length = 2, desc = "总电流:-1000A~+1000A,精度0.1A,偏移1000A,0xFFFF无效")
    private int totalCurrent;
    
    @Field(length = 1, desc = "SOC:0~100%,精度1%,0xFF无效")
    private int soc;
    
    @Field(length = 1, desc = "DC-DC状态:0x01:工作;0x02:断开;0xFE:异常;0xFF:无效")
    private int dcDcStatus;
    
    @Field(length = 1, desc = "挡位:bit0-3:挡位值;bit4:停车挡;bit5:倒车挡;bit6:空挡;bit7:前进挡;0xFF:无效")
    private int gearPosition;
    
    @Field(length = 2, desc = "绝缘电阻:0~60000kΩ,精度1kΩ,0xFFFF无效")
    private int insulationResistance;
    
    @Field(length = 2, desc = "预留")
    private int reserved;
}