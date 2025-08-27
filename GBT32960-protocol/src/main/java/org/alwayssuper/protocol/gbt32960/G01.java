package org.alwayssuper.protocol.gbt32960;

import io.github.yezhihao.protostar.annotation.Field;
import io.github.yezhihao.protostar.annotation.Message;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.alwayssuper.protocol.basics.GBTMessage;
import org.alwayssuper.protocol.commons.GBTRequestType;

import java.time.LocalDateTime;
import java.util.List;

/**
 * G01 车辆登入消息
 * 支持GB/T 32960.3-2016 (version=0) 和 GB/T 32960.3-2025 (version=1) 两个版本
 * 
 * 版本差异:
 * - 2016版: 使用可充电储能子系统相关字段
 * - 2025版: 使用电池管理系统和动力蓄电池包相关字段
 * 
 * 基于T8602模式重构，每个内部类自己管理长度信息
 * 
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
@Message(GBTRequestType.车辆登入)
public class G01 extends GBTMessage {

    // 通用字段 - 两个版本共用
    @Field(length = 6, charset = "BCD", desc = "数据采集时间(YYMMDDHHMMSS)", version = {0, 1})
    private LocalDateTime collectTime;
    
    @Field(length = 2, desc = "登入流水号:车载终端每登入一次,登入流水号自动加1,从1开始循环累加,最大值为65531,循环周期为天", version = {0, 1})
    private int loginSeqNo;
    
    @Field(length = 20, charset = "ASCII", desc = "ICCID:SIM卡ICCID号(ICCID应为终端从SIM卡获取的值,不应人为填写或修改)", version = {0, 1})
    private String iccId;

    // 2016版本充电系统格式
    @Field(length = 1,  version = 0, desc = "V2016:可充电储能子系统数:可充电储能子系统数n,有效值范围:0~250")
    private int subsysCount;

    @Field(length = 1, version = 0, desc = "可充电储能系统编码长度:可充电储能系统编码长度m,有效范围:0~50,0表示不上传该编码")
    private int subsysCodeLen;

    @Field(version = 0,desc = "可充电储能系统编码列表:可充电储能系统编码宜为终端从车辆获取的值")
    private String subsysCodes;

    // 2025版本充电系统格式
    //电池管理系统数:电池管理系统数n,有效值范围:0~20(由bmsPackCounts中的lengthUnit获取)
    private int bmsCount;

    @Field(totalUnit = 1, version = 1, desc = "电池管理系统对应动力蓄电池包个数:电池管理系统对应动力蓄电池包个数m,有效范围:0~50")
    private List<BmsPackCountEntry> bmsPackCounts;

    @Field(version = 1, desc = "动力蓄电池包编码:动力蓄电池包编码按GB/T34014标准,24字节编码")
    private List<BatteryPackEncoding> batteryPackEncodings;

    // BMS电池包个数条目类
    @ToString
    @Data
    @Accessors(chain = true)
    public static class BmsPackCountEntry {
        @Field(length = 1, desc = "该电池管理系统对应动力蓄电池包个数，有效范围:0~50")
        private int batteryPackCount;
    }

    // 动力蓄电池包编码类
    @ToString
    @Data
    @Accessors(chain = true)
    public static class BatteryPackEncoding {
        @Field(length = 24, charset = "ASCII", desc = "动力蓄电池包编码:24字节编码,按GB/T34014标准")
        private String batteryPackCode;
    }

    // 通过bmsPackCounts列表长度返回bmsCount
    public int getBmsCount() {
        return bmsPackCounts == null ? 0 : bmsPackCounts.size();
    }

    @Override
    public int getSerialNo() {
        return loginSeqNo;
    }

}
