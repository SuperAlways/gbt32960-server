package org.alwayssuper.protocol.commons.transform;

import io.github.yezhihao.protostar.PrepareLoadStrategy;
import io.github.yezhihao.protostar.schema.MapSchema;
import io.github.yezhihao.protostar.schema.NumberSchema;

/**
 * 2016版实时消息上报转化器
 * @author alwaysSuper
 */
public class RealTimeConverterV2016 extends MapSchema<Number, Object> {
    public RealTimeConverterV2016() {super(NumberSchema.BYTE_INT, 1);}

    @Override
    protected void addSchemas(PrepareLoadStrategy<Number> prepareLoadStrategy) {

    }
}
