package org.alwayssuper.protocol.gbt32960;

import io.github.yezhihao.protostar.annotation.Field;
import io.github.yezhihao.protostar.annotation.Message;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.alwayssuper.protocol.basics.GBTMessage;
import org.alwayssuper.protocol.commons.GBTRequestType;
import org.alwayssuper.protocol.commons.transform.RealTimeConverterV2016;
import org.alwayssuper.protocol.commons.transform.RealTimeConverterV2025;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * G03 补发信息上报
 * 支持GB/T 32960.3-2016 (version=0) 和 GB/T 32960.3-2025 (version=1) 两个版本
 * 
 * 数据格式与实时信息上报(G02)完全相同，仅命令标识不同
 * 用于补发7日内的历史数据
 * 
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
@Message(GBTRequestType.补发信息上报)
public class G03 extends GBTMessage {
    @Field(length = 6, charset = "BCD", desc = "数据采集时间(YYMMDDHHMMSS)")
    private LocalDateTime collectTime;
    
    @Field(converter = RealTimeConverterV2016.class, desc = "实时信息上报2016版", version = 0)
    @Field(converter = RealTimeConverterV2025.class, desc = "实时信息上报2025版", version = 1)
    private Map<Integer, Object> realTimeData;
    
    // 2025版新增数字签名字段
    @Field(length = 1, desc = "签名类型:0x01:数据经过SM2算法加密;0x02:数据经过RSA算法加密;0x03:数据经过ECC算法加密;其他预留", version = 1)
    private byte signatureType;
    
    @Field(lengthUnit = 2, desc = "签名R值:签名实际R值(由lengthUnit判定的前两个字节确定签名数据R值长度)", version = 1)
    private byte[] rValue;
    
    @Field(lengthUnit = 2, desc = "签名S值:签名实际S值(由lengthUnit判定的前两个字节确定签名数据S值长度)", version = 1)
    private byte[] sValue;
}