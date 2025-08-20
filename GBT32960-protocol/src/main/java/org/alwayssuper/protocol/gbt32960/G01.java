package org.alwayssuper.protocol.gbt32960;

import io.github.yezhihao.protostar.annotation.Field;
import io.github.yezhihao.protostar.annotation.Message;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.alwayssuper.protocol.basics.GBTMessage;
import org.alwayssuper.protocol.commons.GBTRequestType;
import org.alwayssuper.protocol.commons.VersionType;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
@Message(GBTRequestType.车辆登入)
public class G01 extends GBTMessage {

    @Field(length = 6, charset = "BCD", desc = "数据采集时间(YYMMDDHHMMSS)")
    private LocalDateTime collectTime;
    @Field(length = 2, desc = "登入流水号:车载终端每登入一次,登入流水号自动加1,从1开始循环累加,最大值为65531,循环周期为天")
    private int loginSeqNo;
    @Field(length = 20, charset = "ASCII", desc = "ICCID:SIM卡ICCID号(ICCID应为终端从SIM卡获取的值,不应人为填写或修改)")
    private String iccId;
    @Field(length = 1, version = 0, desc = "可充电储能子系统数:可充电储能子系统数n,有效值范围:0~250")
    @Field(length = 1, version = 1, desc = "电池管理系统数:电池管理系统数n,有效值范围:0~20")
    private int subsysCount;
    @Field(length = 1, version = 0, desc = "可充电储能系统编码长度:可充电储能系统编码长度 m,有效范围:0~50,“0”表示不上传该编码")
    private int subsysCodeLen;
    @Field(lengthExpression ="getSubsysCount()", version = 1, desc = "电池管理系统对应动力蓄电池包个数:电池管理系统对应动力蓄电池包个数 m,有效范围:0~50")
    private List<LineBatteryPackCount> bmsBatteryPackCounts;
    @Field(version = 0,desc = "可充电储能系统编码:可充电储能系统编码宜为终端从车辆获取的值")
    private List<Line> subsysCodes;

    @Field(version = 1,desc = "可充电储能系统编码:可充电储能系统编码宜为终端从车辆获取的值")
    private List<BatteryPackEncoding> batteryPackEncodings;


    @ToString
    @Data
    @Accessors(chain = true)
    public static class Line {
        @Field(lengthExpression ="getSubsysCodeLen()", desc = "可充电储能子系统数:可充电储能子系统数n,有效值范围:0~250")
        private String chargeableSubsystemCode;
    }

    @ToString
    @Data
    @Accessors(chain = true)
    public static class LineBatteryPackCount {
        @Field(length = 1, desc = "该电池管理系统对应动力蓄电池包个数，有效范围:0~50")
        private Integer batteryPackCount;
    }

    @ToString
    @Data
    @Accessors(chain = true)
    public static class BatteryPackEncoding {
        @Field(length = 24, desc = "动力蓄电池包编码")
        private String batteryPackEncoding;
    }

    public int getSubsysCodeLen() {
        return subsysCodeLen;
    }
    public int getSubsysCount() {
        return subsysCount;
    }

    @Override
    public int getSerialNo() {
        return loginSeqNo;
    }

}
