package org.alwayssuper.protocol.basics;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.alwayssuper.netmc.core.model.Message;
import org.alwayssuper.netmc.session.Session;
import io.github.yezhihao.protostar.annotation.Field;
import io.github.yezhihao.protostar.util.ToStringBuilder;
import io.netty.buffer.ByteBuf;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;
/**
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
public class GBTMessage implements Message {

    @Field(length = 1, desc = "命令标识")
    protected int messageId;

    @Field(length = 1, desc = "应答标识")
    protected int responseTag;

    @Field(length = 17, charset = "ASCII", desc = "唯一识别码")
    protected String clientId;

    @Field(length = 1, desc = "数据单元加密方式")
    protected int encryptionType;

    @Field(length = 2, desc = "数据单元长度")
    protected int payloadLength;

    /** bcc校验 */
    protected boolean verified = true;

    /** 协议版本 */
    protected int protocolVersion;
    @JsonIgnore
    protected transient Session session;
    @JsonIgnore
    protected transient ByteBuf payload;

    @Override
    public int getSerialNo() {
        return 0;
    }
}
