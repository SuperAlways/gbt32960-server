package org.alwayssuper.protocol.codec;

import io.github.yezhihao.protostar.SchemaManager;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.alwayssuper.protocol.basics.GBTMessage;
import org.alwayssuper.protocol.commons.VersionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * GBTMessageEncoder单元测试
 */
class GBTMessageEncoderTest {

    private GBTMessageEncoder encoder;

    @BeforeEach
    void setUp() {
        // 初始化编码器
        encoder = new GBTMessageEncoder("org.alwayssuper.protocol");
    }

//    @Test
//    void testEncodeWithValidMessage() {
//        // 创建一个有效的消息
//        GBTMessage message = new GBTMessage();
//        message.setProtocolVersion(0); // V2016
//        message.setMessageId(0x01);
//        message.setResponseTag(0x00);
//        message.setClientId("12345678901234567");
//        message.setEncryptionType(0x00);
//        message.setPayloadLength(0x0001);
//
//        // 设置一个简单的payload
//        message.setPayload(Unpooled.buffer().writeByte(0x01));
//
//        // 执行编码
//        ByteBuf result = encoder.encode(message);
//
//        // 验证编码结果
//        assertNotNull(result);
//        assertTrue(result.readableBytes() > 0);
//
//        // 验证头部标识符
//        assertEquals(VersionType.V2016.getHeaderIdentifier(), result.readShort());
//
//        // 验证消息ID
//        assertEquals(0x01, result.readByte());
//
//        // 验证应答标识
//        assertEquals(0x00, result.readByte());
//
//        // 验证客户端ID
//        byte[] clientIdBytes = new byte[17];
//        result.readBytes(clientIdBytes);
//        assertEquals("12345678901234567", new String(clientIdBytes));
//
//        // 重置readerIndex以进行后续测试
//        result.readerIndex(0);
//    }
//
//    @Test
//    void testEncodeWithDifferentVersion() {
//        // 创建一个V2025版本的消息
//        GBTMessage message = new GBTMessage();
//        message.setProtocolVersion(1); // V2025
//        message.setMessageId(0x02);
//        message.setResponseTag(0x01);
//        message.setClientId("98765432109876543");
//        message.setEncryptionType(0x01);
//        message.setPayloadLength(0x0002);
//
//        // 设置一个简单的payload
//        message.setPayload(Unpooled.buffer().writeBytes(new byte[]{0x01, 0x02}));
//
//        // 执行编码
//        ByteBuf result = encoder.encode(message);
//
//        // 验证编码结果
//        assertNotNull(result);
//        assertTrue(result.readableBytes() > 0);
//
//        // 验证头部标识符
//        assertEquals(VersionType.V2025.getHeaderIdentifier(), result.readShort());
//
//        // 验证消息ID
//        assertEquals(0x02, result.readByte());
//
//        // 验证应答标识
//        assertEquals(0x01, result.readByte());
//    }
//
//    @Test
//    void testSignMethod() {
//        // 创建一个ByteBuf
//        ByteBuf buffer = Unpooled.buffer();
//        buffer.writeBytes(new byte[]{0x01, 0x02, 0x03, 0x04});
//
//        // 记录签名前的writerIndex
//        int beforeWriterIndex = buffer.writerIndex();
//
//        // 执行签名
//        ByteBuf result = GBTMessageEncoder.sign(buffer);
//
//        // 验证签名结果
//        assertNotNull(result);
//        assertEquals(beforeWriterIndex + 1, result.writerIndex());
//
//        // 验证校验码已添加
//        result.readerIndex(beforeWriterIndex);
//        byte checksum = result.readByte();
//        // 手动计算校验码进行验证
//        byte expectedChecksum = 0;
//        result.readerIndex(0);
//        for (int i = 0; i < beforeWriterIndex; i++) {
//            expectedChecksum ^= result.getByte(i);
//        }
//        assertEquals(expectedChecksum, checksum);
//    }
}