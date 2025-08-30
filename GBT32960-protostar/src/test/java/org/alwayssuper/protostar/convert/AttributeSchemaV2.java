package org.alwayssuper.protostar.convert;

import org.alwayssuper.protostar.PrepareLoadStrategy;
import org.alwayssuper.protostar.schema.MapSchema;
import org.alwayssuper.protostar.schema.NumberSchema;
import org.alwayssuper.protostar.schema.StringSchema;

public class AttributeSchemaV2 extends MapSchema<Number, Object> {

    public AttributeSchemaV2() {
        super(NumberSchema.BYTE_INT, 1);
    }

    @Override
    protected void addSchemas(PrepareLoadStrategy<Number> schemaRegistry) {
        schemaRegistry
                .addSchema(1, NumberSchema.DWORD_INT)
                .addSchema(2, StringSchema.UTF8)

                .addSchema(3, Attr1.class)
                .addSchema(4, Attr2.Schema.INSTANCE);
    }
}