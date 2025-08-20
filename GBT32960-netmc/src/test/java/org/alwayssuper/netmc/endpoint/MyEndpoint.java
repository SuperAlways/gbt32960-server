package org.alwayssuper.netmc.endpoint;

import org.alwayssuper.netmc.core.annotation.Endpoint;
import org.alwayssuper.netmc.core.annotation.Mapping;
import org.alwayssuper.netmc.model.MyHeader;
import org.alwayssuper.netmc.model.MyMessage;
import org.alwayssuper.netmc.session.Session;

@Endpoint
public class MyEndpoint {

    @Mapping(types = 1, desc = "注册")
    public MyMessage register(MyMessage request, Session session) {
        session.register(request);
        return new MyMessage(new MyHeader(2, "123", 2), "ack");
    }
}
