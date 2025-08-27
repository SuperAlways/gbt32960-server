package org.alwayssuper.protocol.gbt32960;

import io.github.yezhihao.protostar.annotation.Field;
import io.github.yezhihao.protostar.annotation.Message;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.alwayssuper.protocol.basics.GBTMessage;
import org.alwayssuper.protocol.commons.GBTRequestType;

import java.time.LocalDateTime;

/**
 * G06 平台登出
 * 支持GB/T 32960.3-2016 (version=0) 和 GB/T 32960.3-2025 (version=1) 两个版本
 * 
 * 用于平台间登出
 * 
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
@Message(GBTRequestType.平台登出)
public class G06 extends GBTMessage {
    @Field(length = 6, charset = "BCD", desc = "登出时间(YYMMDDHHMMSS)")
    private LocalDateTime logoutTime;
    
    @Field(length = 2, desc = "登出流水号:登出流水号与当次登入流水号一致")
    private int logoutSeqNo;
    
    @Override
    public int getSerialNo() {
        return logoutSeqNo;
    }
}