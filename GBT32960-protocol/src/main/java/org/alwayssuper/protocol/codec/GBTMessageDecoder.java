package org.alwayssuper.protocol.codec;

import io.github.yezhihao.protostar.SchemaManager;
import io.github.yezhihao.protostar.schema.RuntimeSchema;
import io.github.yezhihao.protostar.util.ArrayMap;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.PooledByteBufAllocator;

import io.github.yezhihao.protostar.util.Explain;
import io.netty.buffer.*;
import lombok.extern.slf4j.Slf4j;
import org.alwayssuper.protocol.basics.GBTMessage;
import org.alwayssuper.protocol.commons.JTUtils;
import org.alwayssuper.protocol.commons.VersionType;


/**
 * GBT协议解码器
 * @author alwaysSuper
 */
@Slf4j
public class GBTMessageDecoder {
    private static final ByteBufAllocator ALLOC = PooledByteBufAllocator.DEFAULT;

    private final SchemaManager schemaManager;

    private final ArrayMap<RuntimeSchema> headerSchemaMap;

    public GBTMessageDecoder(String... basePackages) {
        this.schemaManager = new SchemaManager(basePackages);
        this.headerSchemaMap = schemaManager.getRuntimeSchema(GBTMessage.class);
    }

    public GBTMessageDecoder(SchemaManager schemaManager) {
        this.schemaManager = schemaManager;
        this.headerSchemaMap = schemaManager.getRuntimeSchema(GBTMessage.class);
    }
    public GBTMessage decode(ByteBuf input) {return decode(input, null);}

    public GBTMessage decode(ByteBuf input, Explain explain ){

        int version;
        int i = input.readShort();
        VersionType versionType = VersionType.fromProtocolVersion(i);
        version = versionType.getValue();
        boolean verified = verify(input);
        int messageId =  input.getUnsignedByte(2);
        int headLen = JTUtils.headerLength(version);

        RuntimeSchema<GBTMessage> headSchema = headerSchemaMap.get(version);
        RuntimeSchema<GBTMessage> bodySchema = schemaManager.getRuntimeSchema(messageId, version);
        GBTMessage message;
        if (bodySchema == null)
            message = new GBTMessage();
        else
            message = bodySchema.newInstance();
        message.setVerified(verified);
        message.setPayload(input);
        message.setProtocolVersion(version);

        int writerIndex = input.writerIndex();
        input.writerIndex(headLen + 2 );
        headSchema.mergeFrom(input, message, explain);
        //跳过最后一位的效验
        input.writerIndex(writerIndex - 1);
        if (bodySchema != null) {
            int bodyLen = message.getPayloadLength();
            input.readerIndex(headLen);
            bodySchema.mergeFrom(input, message, explain);
        }
        return message;
    }

    /** 校验 */
    public static boolean verify(ByteBuf buf) {
        byte checkCode = JTUtils.bcc(buf, -1);
        return checkCode == buf.getByte(buf.writerIndex() - 1);
    }
}
