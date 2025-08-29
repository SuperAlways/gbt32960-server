package org.alwayssuper.protocol.commons.transform;

import io.github.yezhihao.protostar.PrepareLoadStrategy;
import io.github.yezhihao.protostar.schema.MapSchema;
import io.github.yezhihao.protostar.schema.NumberSchema;
import org.alwayssuper.protocol.commons.transform.realtimev2016.*;

/**
 * 2016版实时消息上报转化器
 * 基于GB/T 32960.3-2016标准和AICoding报文规则文档
 * @author alwaysSuper
 */
public class RealTimeConverterV2016 extends MapSchema<Number, Object> {
    public RealTimeConverterV2016() {
        super(NumberSchema.BYTE_INT, 0);
    }

    @Override
    protected void addSchemas(PrepareLoadStrategy<Number> schemaRegistry) {
        schemaRegistry
                // 基础数据类型 (按标准表8顺序)
                .addSchema(RealTimeTypeV2016.整车数据, Vehicle.class)
                .addSchema(RealTimeTypeV2016.驱动电机数据, DriveMotor.class)
                .addSchema(RealTimeTypeV2016.燃料电池数据, FuelCellData.class)  // 新增
                .addSchema(RealTimeTypeV2016.发动机数据, EngineData.class)      // 新增
                .addSchema(RealTimeTypeV2016.车辆位置数据, VehiclePosition.class)
                .addSchema(RealTimeTypeV2016.极值数据, ExtremeData.class)
                .addSchema(RealTimeTypeV2016.报警数据, AlarmData.class);
    }
}
