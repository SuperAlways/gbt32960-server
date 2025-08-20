package org.alwayssuper.protocol.commons.transform;

import io.github.yezhihao.protostar.PrepareLoadStrategy;
import io.github.yezhihao.protostar.schema.MapSchema;
import io.github.yezhihao.protostar.schema.NumberSchema;
import org.alwayssuper.protocol.commons.transform.realtimev2025.Vehicle;

/**
 * 2025版实时消息上报转化器
 * @author alwaysSuper
 */
public class RealTimeConverterV2025 extends MapSchema<Number, Object> {
    public RealTimeConverterV2025() {super(NumberSchema.BYTE_INT, 1);}

    @Override
    protected void addSchemas(PrepareLoadStrategy<Number> schemaRegistry) {
        schemaRegistry.addSchema(RealTimeTypeV2025.整车数据, Vehicle.class);

    }
}
