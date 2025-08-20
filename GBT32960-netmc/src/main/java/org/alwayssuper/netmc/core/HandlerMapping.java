package org.alwayssuper.netmc.core;

import org.alwayssuper.netmc.core.handler.Handler;

/**
 * 消息映射接口
 * @author yezhihao
 * https://gitee.com/yezhihao/jt808-server
 */
public interface HandlerMapping {

    Handler getHandler(int messageId);

}