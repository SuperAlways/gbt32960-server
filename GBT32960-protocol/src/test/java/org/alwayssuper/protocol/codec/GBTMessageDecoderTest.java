package org.alwayssuper.protocol.codec;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.alwayssuper.protocol.basics.GBTMessage;
import org.alwayssuper.protocol.commons.VersionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * GBTMessageDecoder单元测试
 */
class GBTMessageDecoderTest {

    private GBTMessageDecoder decoder;

    @BeforeEach
    void setUp() {
        // 初始化解码器
        decoder = new GBTMessageDecoder("org.alwayssuper.protocol");
    }

    @Test
    void testDecodeWithValidMessage() {
        // 创建一个有效的消息
        ByteBuf buffer = Unpooled.buffer();
        
        // 写入头部标识符
        buffer.writeShort(VersionType.V2016.getHeaderIdentifier());
        
        // 写入消息内容（这里只是一个示例）
        buffer.writeByte(0x01); // messageId
        buffer.writeByte(0x00); // responseTag
        buffer.writeBytes("12345678901234567".getBytes()); // clientId
        buffer.writeByte(0x00); // encryptionType
        buffer.writeShort(0x0001); // payloadLength
        buffer.writeByte(0x01); // payload
        
        // 计算并写入校验码
        byte checksum = 0;
        for (int i = 0; i < buffer.writerIndex(); i++) {
            checksum ^= buffer.getByte(i);
        }
        buffer.writeByte(checksum);
        
        // 执行解码
        GBTMessage message = decoder.decode(buffer);
        
        // 验证解码结果
        assertNotNull(message);
        assertEquals(0, message.getProtocolVersion());
        assertTrue(message.isVerified());
        assertEquals(0x01, message.getMessageId());
    }

    @Test
    void testDecodeWithInvalidChecksum() {
        // 创建一个校验和无效的消息
        ByteBuf buffer = Unpooled.buffer();
        
        // 写入头部标识符
        buffer.writeShort(VersionType.V2016.getHeaderIdentifier());
        
        // 写入消息内容
        buffer.writeByte(0x01); // messageId
        buffer.writeByte(0x00); // responseTag
        buffer.writeBytes("12345678901234567".getBytes()); // clientId
        buffer.writeByte(0x00); // encryptionType
        buffer.writeShort(0x0001); // payloadLength
        buffer.writeByte(0x01); // payload
        
        // 写入错误的校验码
        buffer.writeByte(0x00);
        
        // 执行解码
        GBTMessage message = decoder.decode(buffer);
        
        // 验证解码结果
        assertNotNull(message);
        assertEquals(0, message.getProtocolVersion());
        assertFalse(message.isVerified());
        assertEquals(0x01, message.getMessageId());
    }

    @Test
    void testVerifyMethodWithValidChecksum() {
        // 创建一个带有有效校验和的缓冲区
        ByteBuf buffer = Unpooled.buffer();
        
        // 写入一些数据
        buffer.writeBytes(new byte[]{0x01, 0x02, 0x03, 0x04});
        
        // 计算并写入校验码
        byte checksum = 0;
        for (int i = 0; i < buffer.writerIndex(); i++) {
            checksum ^= buffer.getByte(i);
        }
        buffer.writeByte(checksum);
        
        // 验证校验方法
        assertTrue(GBTMessageDecoder.verify(buffer));
    }

    @Test
    void testVerifyMethodWithInvalidChecksum() {
        // 创建一个带有无效校验和的缓冲区
        ByteBuf buffer = Unpooled.buffer();
        
        // 写入一些数据
        buffer.writeBytes(new byte[]{0x01, 0x02, 0x03, 0x04});
        
        // 写入错误的校验码
        buffer.writeByte(0x00);
        
        // 验证校验方法
        assertFalse(GBTMessageDecoder.verify(buffer));
    }
}