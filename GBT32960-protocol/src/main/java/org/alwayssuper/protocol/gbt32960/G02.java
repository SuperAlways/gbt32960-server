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
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
@Message(GBTRequestType.实时信息上报)
public class G02 extends GBTMessage {
    @Field(length = 6, charset = "BCD", desc = "数据采集时间(YYMMDDHHMMSS)")
    private LocalDateTime collectTime;
    @Field(converter = RealTimeConverterV2016.class, desc = "实时信息上报2016版", version = 0)
    @Field(converter = RealTimeConverterV2025.class, desc = "实时信息上报2025版", version = 1)
    private Map<Integer, Object> realTimeData;
    @Field(length = 1, desc = "签名类型:0x01:数据经过 SM2算法加密;0x02:数据经过 RSA 算法加密;0x03:数据经过 ECC算法加密;其他预留", version = 1)
    private byte signatureType;
    @Field(lengthUnit = 2, desc = "签名R值:签名实际R值(由lengthUnit判定的前两个字节确定签名数据R值长度)", version = 1)
    private byte[] rValue;
    @Field(lengthUnit = 2, desc = "签名S值:签名实际S值(由lengthUnit判定的前两个字节确定签名数据S值长度)", version = 1)
    private byte[] sValue;
}
