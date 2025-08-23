package org.alwayssuper.netmc.codec;

import org.alwayssuper.netmc.session.Session;
import org.alwayssuper.netmc.core.model.Message;
import io.netty.buffer.ByteBuf;

/**
 * 基础消息解码
 * @author yezhihao
 * https://gitee.com/yezhihao/jt808-server
 */
public interface MessageDecoder<T extends Message> {

    T decode(ByteBuf buf, Session session);

}