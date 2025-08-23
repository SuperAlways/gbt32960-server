package org.alwayssuper.web.endpoint;

import lombok.extern.slf4j.Slf4j;
import org.alwayssuper.netmc.core.HandlerInterceptor;
import org.alwayssuper.netmc.session.Session;
import org.alwayssuper.protocol.basics.GBTMessage;
import org.alwayssuper.protocol.commons.GBTRequestType;
import org.alwayssuper.protocol.commons.GBTResponseType;
import org.springframework.stereotype.Component;

/**
 * @author alwaysSuper
 */
@Slf4j
@Component
public class GBTHandlerInterceptor implements HandlerInterceptor<GBTMessage> {

    /** 未找到对应的Handle */
    @Override
    public GBTMessage notSupported(GBTMessage request, Session session) {
        GBTMessage response = null;
        if(request.getResponseType() == GBTResponseType.命令){
            response = responseMessage(request, GBTResponseType.其他错误);
        }
        log.info("{}\n<<<<-未识别的消息{}\n>>>>-{}", session, request, response);
        return response;
    }

    /** 调用之前 */
    @Override
    public boolean beforeHandle(GBTMessage request, Session session) {
        int messageId = request.getMessageId();
        // 车辆登入和平台登入消息无需验证注册状态
        if (messageId == GBTRequestType.车辆登入 || messageId == GBTRequestType.平台登入) {
            return true;
        }
        // 其他消息需要验证设备是否已注册
        if (!session.isRegistered()) {
            log.warn("{}未注册的设备<<<<-{}", session, request);
            return false;
        }
        // 🔥 修复错误：已注册设备应该允许处理，返回true
        return true;
    }

    /** 调用之后，返回值为void的 */
    @Override
    public GBTMessage successful(GBTMessage request, Session session) {
        return request.getResponseType() == GBTResponseType.命令 ? responseMessage(request, GBTResponseType.成功) : null;
    }

    /** 调用之后 */
    @Override
    public void afterHandle(GBTMessage request, GBTMessage response, Session session) {

    }

    /** 调用之后抛出异常的 */
    @Override
    public GBTMessage exceptional(GBTMessage request, Session session, Throwable e) {
        GBTMessage response = null;
        if(request.getResponseType() == GBTResponseType.命令){
            response = responseMessage(request, GBTResponseType.其他错误);
        }
        log.warn(session + "\n<<<<-" + request + "\n>>>>-" + response + '\n', e);
        return response;
    }

    private GBTMessage responseMessage(GBTMessage request, Integer responseType){
        GBTMessage response = new GBTMessage();
        response.copyBy(request);
        response.setResponseType(responseType);
        response.setPayloadLength(0);
        return response;
    }
}
