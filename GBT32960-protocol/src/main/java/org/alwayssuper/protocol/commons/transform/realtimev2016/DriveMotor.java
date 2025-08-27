package org.alwayssuper.protocol.commons.transform.realtimev2016;

import io.github.yezhihao.protostar.annotation.Field;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 2016版驱动电机数据格式 (0x02)
 * 参考AICoding报文规则文档
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
public class DriveMotor {
    // 驱动电机个数:1~253个(由motorInfoList的totalUnit获取)
    private int motorCount;
    
    @Field(totalUnit = 1, desc = "电机信息列表")
    private List<MotorInfo> motorInfoList;

    @ToString
    @Data
    @Accessors(chain = true)
    public static class MotorInfo {
        @Field(length = 1, desc = "驱动电机序号:1~253")
        private int motorNumber;
        
        @Field(length = 1, desc = "驱动电机状态:0x01:耗电;0x02:发电;0x03:关闭;0x04:准备;0xFE:异常;0xFF:无效")
        private int motorStatus;
        
        @Field(length = 1, desc = "驱动电机控制器温度:-40℃~210℃,偏移40℃,0xFF无效")
        private int controllerTemperature;
        
        @Field(length = 2, desc = "驱动电机转速:-20000~45531r/min,偏移20000,0xFFFF无效")
        private int motorSpeed;
        
        @Field(length = 2, desc = "驱动电机转矩:-2000~4553.1N·m,精度0.1,偏移20000,0xFFFF无效")
        private int motorTorque;
        
        @Field(length = 1, desc = "驱动电机温度:-40℃~210℃,偏移40℃,0xFF无效")
        private int motorTemperature;
        
        @Field(length = 2, desc = "电机控制器输入电压:0~6000V,精度0.1V,0xFFFF无效")
        private int inputVoltage;
        
        @Field(length = 2, desc = "电机控制器直流母线电流:-1000A~+1000A,精度0.1A,偏移1000A,0xFFFF无效")
        private int dcBusCurrent;
    }
    
    // 通过motorInfoList列表长度返回motorCount
    public int getMotorCount() {
        return motorInfoList == null ? 0 : motorInfoList.size();
    }
}