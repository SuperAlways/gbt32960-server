package org.alwayssuper.protocol.commons.transform.realtimev2025;

import io.github.yezhihao.protostar.annotation.Field;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 2025版发动机数据格式 (0x04)
 * 参考GB/T 32960.3-2025标准表20
 * @author alwaysSuper
 */
@ToString
@Data
@Accessors(chain = true)
public class EngineData {
    @Field(length = 2, desc = "曲轴转速:有效范围0~60000(表示0r/min~60000r/min)")
    private int crankshaftSpeed;
}