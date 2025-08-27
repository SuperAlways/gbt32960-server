package org.alwayssuper.protocol.commons.transform.realtimev2025;

import io.github.yezhihao.protostar.annotation.Field;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 2025版驱动电机数据格式 (0x02)
 * 参考GB/T 32960.3-2025标准表15-16
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
public class DriveMotorData {
    // 驱动电机个数:1~253个驱动电机个数(由driveMotorList的totalUnit获取)
    private int driveMotorCount;
    
    @Field(totalUnit = 1, desc = "驱动电机总成信息列表")
    private List<DriveMotorInfo> driveMotorList;
    
    @ToString
    @Data
    @Accessors(chain = true)
    public static class DriveMotorInfo {
        @Field(length = 1, desc = "驱动电机序号:有效值范围1~253")
        private int driveMotorSequence;
        
        @Field(length = 1, desc = "驱动电机状态:0x01:耗电;0x02:发电;0x03:关闭状态;0x04:准备状态")
        private int driveMotorStatus;
        
        @Field(length = 1, desc = "驱动电机控制器温度:有效值范围0~250(偏移量40℃)")
        private int controllerTemperature;
        
        @Field(length = 2, desc = "驱动电机转速:有效值范围0~65531(偏移量32000r/min)")
        private int driveMotorSpeed;
        
        @Field(length = 4, desc = "驱动电机转矩:有效值范围0~400000(偏移量20000N·m,精度0.1N·m)")
        private int driveMotorTorque;
        
        @Field(length = 1, desc = "驱动电机温度:有效值范围0~250(偏移量40℃)")
        private int driveMotorTemperature;
    }
    
    // 通过driveMotorList列表长度返回driveMotorCount
    public int getDriveMotorCount() {
        return driveMotorList == null ? 0 : driveMotorList.size();
    }
}