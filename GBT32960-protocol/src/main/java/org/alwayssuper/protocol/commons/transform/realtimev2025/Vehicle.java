package org.alwayssuper.protocol.commons.transform.realtimev2025;

import io.github.yezhihao.protostar.annotation.Field;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 车辆数据
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
public class Vehicle {
    @Field(length = 1, desc = "车辆状态")
    private int vehicleStatus;
    @Field(length = 1, desc = "充电状态")
    private int chargingStatus;
    @Field(length = 1, desc = "车速运行模式")
    private int operationMode;
    @Field(length = 2, desc = "车速")
    private int speed;
    @Field(length = 4, desc = "累计里程")
    private int odometer;
    @Field(length = 2, desc = "总电压")
    private int totalVoltage;
    @Field(length = 2, desc = "总电流")
    private int totalCurrent;
    @Field(length = 1, desc = "SOC")
    private int soc;
    @Field(length = 1, desc = "DC-DC状态")
    private int dcDcStatus;
    @Field(length = 1, desc = "挡位")
    private int gearPosition;
    @Field(length = 2, desc = "高压对地绝缘电阻")
    private int insulationResistance;
}
