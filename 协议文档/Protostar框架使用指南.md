# Protostar框架使用指南 - AIcoding专用

## 概述

Protostar是一个基于注解的二进制协议序列化框架，通过`@Field`注解定义字段的序列化和反序列化规则，支持多版本协议。

## 核心注解 - @Field

### 基本参数

| 参数 | 类型 | 说明 | 示例 |
|------|------|------|------|
| `length` | int | 固定字段长度（字节数），-1表示读取剩余所有 | `@Field(length = 4)` |
| `charset` | String | 字符编码：BCD、HEX、GBK、UTF-8、ASCII | `@Field(charset = "BCD")` |
| `desc` | String | 字段描述，用于调试和文档 | `@Field(desc = "车辆状态")` |
| `version` | int[] | 支持的版本号，空表示所有版本 | `@Field(version = {0, 1})` |

### 高级参数

| 参数 | 类型 | 说明 | 使用场景 |
|------|------|------|----------|
| `lengthUnit` | int | 前置长度单位（1-4字节） | 变长字段有前置长度 |
| `totalUnit` | int | 前置数量单位（1-4字节） | 集合/数组有前置数量 |
| `lengthExpression` | String | 长度表达式，引用同类字段 | 条件长度字段 |
| `converter` | Class | 自定义转换器 | 复杂数据结构 |

## 字段类型处理

### 1. 基本类型字段

```java
// 固定长度整型
@Field(length = 2, desc = "车速")
private int speed;

// BCD编码时间
@Field(length = 6, charset = "BCD", desc = "采集时间")
private LocalDateTime collectTime;

// ASCII字符串
@Field(length = 20, charset = "ASCII", desc = "ICCID")
private String iccId;
```

### 2. 变长字段 - lengthUnit

**核心机制**：自动读写前置的长度字节

```java
// 前置1字节表示字符串长度
@Field(lengthUnit = 1, desc = "终端型号")
private String deviceModel;

// 前置4字节表示数据包长度
@Field(lengthUnit = 4, desc = "升级数据包")
private byte[] packet;
```

**字节流结构**：
```
[长度字节][实际数据]
  1-4字节    变长内容
```

### 3. 集合字段 - totalUnit

**核心机制**：自动读写前置的数量字节

```java
// 前置1字节表示参数个数
@Field(totalUnit = 1, desc = "参数列表")
private Map<Integer, Object> parameters;

// 前置2字节表示拐点个数
@Field(totalUnit = 2, desc = "拐点列表")
private List<Point> points;
```

**字节流结构**：
```
[数量字节][数据项1][数据项2]...[数据项N]
  1-4字节   固定格式  固定格式     固定格式
```

### 4. 条件字段 - lengthExpression

**核心机制**：根据表达式动态确定字段长度

```java
// 基于属性位的条件字段
@Field(length = 6, lengthExpression = "attrBit(0) ? 6 : 0", 
       charset = "BCD", desc = "起始时间")
private LocalDateTime startTime;

// 基于前置字段值的条件字段  
@Field(lengthExpression = "id", desc = "变长字符串")
private String content;
```

**表达式上下文**：表达式在**当前对象实例**中执行，只能访问**同一个类**的字段和方法。

### 5. lengthExpression的作用域机制

**关键原理**：表达式通过`expression.getValue(obj, Integer.class)`在目标对象实例上执行，其中`obj`是当前字段所属的对象实例。

#### ✅ 正确用法 - 静态内部类访问自身成员

```java
public static class Rectangle {
    @Field(length = 2, desc = "区域属性")
    private int attribute;  // 同一类的字段
    
    // 表达式引用同一类的方法
    @Field(length = 6, lengthExpression = "attrBit(0) ? 6 : 0", 
           charset = "BCD", desc = "起始时间")
    private LocalDateTime startTime;
    
    // 同一类中定义的方法
    public boolean attrBit(int i) {
        return Bit.isTrue(attribute, i);  // 访问同一对象的attribute字段
    }
}
```

**工作流程**：
1. protostar解析`Rectangle`对象实例
2. 在该实例上执行表达式`"attrBit(0) ? 6 : 0"`
3. 调用同一实例的`attrBit(0)`方法
4. 方法访问同一实例的`attribute`字段
5. 返回动态计算的长度（6或0）

#### ❌ 错误用法 - 静态内部类访问外部类成员

```java
public class G01 extends GBTMessage {
    private int subsysCodeLen;  // 外部类字段
    
    public static class SubsysCodeEntry {
        // ❌ 尝试调用外部类方法
        @Field(lengthExpression = "getSubsysCodeLen()", desc = "编码")
        private String code;
    }
    
    public int getSubsysCodeLen() {  // 外部类方法
        return subsysCodeLen;
    }
}
```

**失败原因**：
- 表达式在`SubsysCodeEntry`实例上执行
- `SubsysCodeEntry`实例中不存在`getSubsysCodeLen()`方法
- 静态内部类无法访问外部类的实例成员

## 版本支持

### 版本标识

```java
// 2016版本字段
@Field(length = 1, version = 0, desc = "子系统数")
private int subsysCount2016;

// 2025版本字段
@Field(length = 1, version = 1, desc = "BMS数")
private int bmsCount;

// 通用字段（所有版本）
@Field(length = 6, charset = "BCD", version = {0, 1}, desc = "采集时间")
private LocalDateTime collectTime;
```

### 版本字段组织

```java
public class VersionedMessage extends BaseMessage {
    // 通用字段在前
    @Field(length = 6, charset = "BCD", version = {0, 1})
    private LocalDateTime time;
    
    // 版本专用字段分组
    // 2016版本字段
    @Field(length = 1, version = 0, desc = "字段A")
    private int fieldA2016;
    
    @Field(version = 0, desc = "列表A")  
    private List<ItemA> listA;
    
    // 2025版本字段
    @Field(length = 1, version = 1, desc = "字段B")
    private int fieldB2025;
    
    @Field(version = 1, desc = "列表B")
    private List<ItemB> listB;
}
```

## 内部类字段定义

### 静态内部类

```java
@Data
@Accessors(chain = true)
public static class ItemEntry {
    @Field(length = 1, desc = "类型")
    private int type;
    
    @Field(lengthUnit = 1, desc = "内容")  // 使用lengthUnit而不是lengthExpression
    private String content;
}
```

**重要**：静态内部类无法访问外部类实例方法，不能使用`lengthExpression`引用外部方法。

## 实际应用模式

### 1. JT808协议T0104消息 - 参数查询应答

```java
@Message(JT808.查询终端参数应答)
public class T0104 extends JTMessage {
    @Field(length = 2, desc = "应答流水号")
    private int responseSerialNo;
    
    @Field(totalUnit = 1, desc = "参数项列表", converter = ParameterConverter.class)
    private Map<Integer, Object> parameters;
}
```

**字节流**：`[应答流水号2字节][参数个数1字节][参数项1][参数项2]...`

### 2. JT808协议T0704消息 - 批量位置汇报

```java  
@Message(JT808.批量位置汇报)
public class T0704 extends JTMessage {
    @Field(length = 1, desc = "位置数据类型")
    private int type;
    
    @Field(lengthUnit = 2, desc = "位置汇报数据项")
    private List<T0200> items;
}
```

**字节流**：`[类型1字节][数据长度2字节][位置数据1][位置数据2]...`

### 3. JT808协议T8602消息 - 矩形区域设置

**完整的lengthExpression使用案例**

```java
@Message(JT808.设置矩形区域)
public class T8602 extends JTMessage {
    @Field(length = 1, desc = "设置属性")
    private int action;
    
    @Field(totalUnit = 1, desc = "区域项")
    private List<Rectangle> items;

    public static class Rectangle {
        @Field(length = 4, desc = "区域ID")
        private int id;
        
        @Field(length = 2, desc = "区域属性")
        private int attribute;  // 位标志字段
        
        // 基础坐标字段（固定长度）
        @Field(length = 4, desc = "左上点纬度")
        private int latitudeUL;
        @Field(length = 4, desc = "左上点经度")  
        private int longitudeUL;
        @Field(length = 4, desc = "右下点纬度")
        private int latitudeLR;
        @Field(length = 4, desc = "右下点经度")
        private int longitudeLR;
        
        // 条件字段：基于attribute的0位
        @Field(length = 6, lengthExpression = "attrBit(0) ? 6 : 0", 
               charset = "BCD", desc = "起始时间(若区域属性0位为0则没有该字段)")
        private LocalDateTime startTime;
        
        @Field(length = 6, lengthExpression = "attrBit(0) ? 6 : 0", 
               charset = "BCD", desc = "结束时间(若区域属性0位为0则没有该字段)")
        private LocalDateTime endTime;
        
        // 条件字段：基于attribute的1位
        @Field(length = 2, lengthExpression = "attrBit(1) ? 2 : 0", 
               desc = "最高速度(公里每小时,若区域属性1位为0则没有该字段)")
        private Integer maxSpeed;
        
        @Field(length = 1, lengthExpression = "attrBit(1) ? 1 : 0", 
               desc = "超速持续时间(秒,若区域属性1位为0则没有该字段)")
        private Integer duration;
        
        // 版本字段 + 变长字段组合
        @Field(lengthUnit = 2, desc = "区域名称", version = 1)
        private String name;
        
        // 关键：同一类中的方法实现
        public boolean attrBit(int i) {
            return Bit.isTrue(attribute, i);  // 检查attribute字段的第i位
        }
        
        // setter方法：自动维护attribute位标志
        public void setStartTime(LocalDateTime startTime) {
            this.attribute = Bit.set(attribute, 0, startTime != null);
            this.startTime = startTime;
        }
        
        public void setMaxSpeed(Integer maxSpeed) {
            this.attribute = Bit.set(attribute, 1, maxSpeed != null);
            this.maxSpeed = maxSpeed;
        }
    }
}
```

**字节流结构**：
```
[设置属性1字节][区域数量1字节]
[区域ID4字节][区域属性2字节][坐标16字节]
[条件时间字段0或12字节][条件速度字段0或3字节][区域名称变长字段]
```

**关键特性**：
- 使用`attribute`位字段控制条件字段的存在
- `attrBit()`方法提供位检查功能
- setter方法自动维护位标志的一致性
- 支持字段的动态包含/排除

## GBT32960协议适配指南

### 问题场景
GBT32960协议中的列表字段通过前置的计数字段确定数量，而不是使用前置数量字节。

### 解决方案

#### ❌ 错误用法
```java
// 这样会导致空指针异常
@Field(lengthExpression = "getSubsysCount()", desc = "系统编码")
private List<SubsysCodeEntry> codes;

public static class SubsysCodeEntry {
    // 静态内部类无法访问外部类方法
    @Field(lengthExpression = "getSubsysCodeLen()", desc = "编码")
    private String code;
}
```

#### ✅ 正确用法

基于T8602的成功模式，为GBT32960提供以下解决方案：

```java
// 方案1：内部类包含长度字段 - 推荐
public static class SubsysCodeEntry {
    @Field(length = 1, desc = "编码长度")  
    private int codeLen;  // 每个条目自己维护长度
    
    @Field(lengthExpression = "codeLen", desc = "可充电储能系统编码")
    private String chargeableSubsystemCode;
    
    // 提供getter给lengthExpression使用
    public int getCodeLen() {
        return codeLen;
    }
}

// 方案2：使用lengthUnit（如果协议有前置长度字节）
public static class SubsysCodeEntry {
    @Field(lengthUnit = 1, desc = "可充电储能系统编码")
    private String chargeableSubsystemCode;
}

// 方案3：使用固定长度（如果协议允许）
public static class SubsysCodeEntry {
    @Field(length = 50, desc = "可充电储能系统编码")  // 按协议最大长度
    private String chargeableSubsystemCode;
}

// 方案4：自定义转换器（处理复杂逻辑）
@Field(converter = SubsysCodeListConverter.class, desc = "系统编码列表")
private List<SubsysCodeEntry> subsysCodes;
```

#### 🔧 T8602模式应用示例

将T8602的成功模式应用到GBT32960：

```java
public static class BatteryPackEntry {
    @Field(length = 1, desc = "电池包属性")
    private int packAttribute;  // 位标志控制字段
    
    @Field(length = 24, desc = "电池包编码")
    private String packCode;
    
    // 条件字段：基于属性位
    @Field(length = 4, lengthExpression = "hasVoltage() ? 4 : 0", 
           desc = "电池包电压")
    private Integer voltage;
    
    @Field(length = 4, lengthExpression = "hasCurrent() ? 4 : 0", 
           desc = "电池包电流") 
    private Integer current;
    
    // 同一类中的检查方法
    public boolean hasVoltage() {
        return (packAttribute & 0x01) != 0;
    }
    
    public boolean hasCurrent() {
        return (packAttribute & 0x02) != 0;
    }
}
```

## 调试技巧

### 1. 查看生成的Schema
```java
ArrayMap<RuntimeSchema> schemas = ProtostarUtil.getRuntimeSchema(G01.class);
RuntimeSchema<G01> schema = schemas.get(0); // 版本0
System.out.println(schema);
```

### 2. 测试序列化
```java
G01 message = new G01();
// 设置字段...

ByteBuf buffer = Unpooled.buffer();
schema.writeTo(buffer, message);
String hex = ByteBufUtil.hexDump(buffer);
System.out.println("序列化结果: " + hex);
```

### 3. 测试反序列化
```java
G01 parsed = schema.readFrom(buffer);
System.out.println("反序列化结果: " + parsed);
```

## JT808-server项目中的@Field converter实际应用案例

### 1. PassthroughConverter - 透传消息转换器

**使用位置：** `T8900.java`、`T0900.java`

```java
@Field(desc = "透传消息", converter = PassthroughConverter.class)
private KeyValuePair<Integer, Object> message;
```

**转换器实现：**
```java
public class PassthroughConverter extends MapSchema<Number, Object> {
    public PassthroughConverter() {
        super(NumberSchema.BYTE_INT, 0);  // key为BYTE类型，默认长度0
    }

    @Override
    protected void addSchemas(PrepareLoadStrategy<Number> schemaRegistry) {
        schemaRegistry
                .addSchema(0, ArraySchema.BYTES)  // 默认透传数据
                .addSchema(PeripheralStatus.key, PeripheralStatus.Schema.INSTANCE)  // 外设状态
                .addSchema(PeripheralSystem.key, PeripheralSystem.Schema.INSTANCE); // 外设系统信息
    }
}
```

**应用场景：**
- 根据透传类型ID(第1字节)动态解析不同数据结构
- `0x00`: GNSS模块详细定位数据 → `byte[]`
- `0x0B`: 道路运输证IC卡信息 → `byte[]`  
- `PeripheralStatus.key`: 外设状态信息 → `PeripheralStatus`对象
- `PeripheralSystem.key`: 外设传感器信息 → `PeripheralSystem`对象

### 2. ParameterConverter - 终端参数转换器

**使用位置：** `T8103.java`、`T0104.java`

```java
@Field(totalUnit = 1, desc = "参数项列表", converter = ParameterConverter.class)
private Map<Integer, Object> parameters;
```

**转换器实现：**
```java
public class ParameterConverter extends MapSchema<Number, Object> {
    public ParameterConverter() {
        super(NumberSchema.DWORD_INT, 1);  // key为DWORD类型，长度单位1字节
    }

    @Override
    protected void addSchemas(PrepareLoadStrategy<Number> schemaRegistry) {
        schemaRegistry
                // 数值型参数
                .addSchema(0x0001, NumberSchema.DWORD_LONG)     // 终端心跳发送间隔
                .addSchema(0x0002, NumberSchema.DWORD_LONG)     // TCP消息应答超时时间
                .addSchema(0x0055, NumberSchema.DWORD_LONG)     // 最高速度
                
                // 字符串参数
                .addSchema(0x0010, StringSchema.GBK)            // 主服务器APN
                .addSchema(0x0013, StringSchema.GBK)            // 主服务器地址
                .addSchema(0x0040, StringSchema.GBK)            // 监控平台电话号码
                
                // 复合参数对象
                .addSchema(ParamVideo.key, ParamVideo.class)            // 音视频参数设置
                .addSchema(ParamADAS.key, ParamADAS.class)              // 高级驾驶辅助系统参数
                .addSchema(ParamDSM.key, ParamDSM.class);               // 驾驶员状态监测系统参数
    }
}
```

**字节流结构：**
```
[参数个数1字节][参数ID1-4字节][参数长度1字节][参数值][参数ID2-4字节][参数长度1字节][参数值]...
```

**支持的参数类型：**
- **数值型参数**：心跳间隔、超时时间、最高速度等 → `Long`类型
- **字符串参数**：服务器地址、电话号码等 → `String`类型  
- **复合参数**：音视频设置、ADAS参数等 → 自定义对象类型

### 3. AttributeConverter - 位置附加信息转换器

**使用位置：** `T0200.java`

```java
@Field(converter = AttributeConverter.class, desc = "位置附加信息", version = {-1, 0})
@Field(converter = AttributeConverterYue.class, desc = "位置附加信息(粤标)", version = 1)
private Map<Integer, Object> attributes;
```

**转换器实现：**
```java
public class AttributeConverter extends MapSchema<Number, Object> {
    public AttributeConverter() {
        super(NumberSchema.BYTE_INT, 1);  // key为BYTE类型，长度单位1字节
    }

    @Override
    protected void addSchemas(PrepareLoadStrategy<Number> schemaRegistry) {
        schemaRegistry
                // 基础附加信息
                .addSchema(AttributeKey.Mileage, NumberSchema.DWORD_LONG)       // 里程
                .addSchema(AttributeKey.Fuel, NumberSchema.WORD_INT)            // 燃油量  
                .addSchema(AttributeKey.Speed, NumberSchema.WORD_INT)           // 速度
                
                // 报警相关
                .addSchema(AttributeKey.OverSpeedAlarm, OverSpeedAlarm.SCHEMA)  // 超速报警
                .addSchema(AttributeKey.InOutAreaAlarm, InOutAreaAlarm.SCHEMA)  // 进出区域报警
                
                // 苏标扩展
                .addSchema(AttributeKey.AlarmADAS, ProtostarUtil.getRuntimeSchema(AlarmADAS.class, 0))  // ADAS报警
                .addSchema(AttributeKey.AlarmDSM, ProtostarUtil.getRuntimeSchema(AlarmDSM.class, 0))    // DSM报警
                .addSchema(AttributeKey.AlarmTPMS, ProtostarUtil.getRuntimeSchema(AlarmTPMS.class, 0)); // 胎压报警
    }
}
```

**版本支持特性：**
- **通用版本** (`version = {-1, 0}`): 使用`AttributeConverter`
- **粤标版本** (`version = 1`): 使用`AttributeConverterYue`
- 同一字段在不同协议版本下使用不同的转换器

## converter设计模式总结

### 1. 核心架构模式

**继承关系：** `MapSchema<K, V>` ← `具体Converter类`

```java
public class CustomConverter extends MapSchema<Number, Object> {
    public CustomConverter() {
        super(keySchema, lengthUnit);  // 构造器配置key类型和长度单位
    }
    
    @Override
    protected void addSchemas(PrepareLoadStrategy<Number> schemaRegistry) {
        // 注册ID到Schema的映射关系
    }
}
```

### 2. 转换器参数配置

| 参数 | 说明 | 示例 |
|------|------|------|
| `keySchema` | Key的数据类型和长度 | `NumberSchema.BYTE_INT`(1字节)、`NumberSchema.DWORD_INT`(4字节) |
| `lengthUnit` | Value的前置长度字节数 | `0`(无长度)、`1`(1字节长度)、`2`(2字节长度) |

### 3. Schema类型映射

| Schema类型 | 用途 | 示例 |
|-----------|------|------|
| `NumberSchema.DWORD_LONG` | 4字节数值 | 心跳间隔、超时时间 |
| `StringSchema.GBK` | GBK编码字符串 | 服务器地址、电话号码 |
| `ArraySchema.BYTES` | 字节数组 | 原始数据、透传内容 |
| `自定义类.class` | 复合对象 | 音视频参数、报警参数 |
| `ProtostarUtil.getRuntimeSchema()` | 运行时Schema | 支持版本化的复合对象 |

### 4. 字节流解析机制

**PassthroughConverter字节流：**
```
[透传类型1字节][数据内容N字节]
```

**ParameterConverter字节流：** 
```
[参数个数1字节][参数ID1-4字节][参数长度1字节][参数值][参数ID2-4字节][参数长度1字节][参数值]...
```

**AttributeConverter字节流：**
```
[附加信息ID1-1字节][附加信息长度1字节][附加信息值][附加信息ID2-1字节][附加信息长度1字节][附加信息值]...
```

## GBT32960协议converter应用指南

### 推荐的Converter实现模式

基于JT808成功经验，为GBT32960协议提供以下转换器模式：

```java
// 1. 车辆基本信息转换器
public class VehicleInfoConverter extends MapSchema<Number, Object> {
    public VehicleInfoConverter() {
        super(NumberSchema.BYTE_INT, 1);  // 信息类型1字节，长度1字节
    }

    @Override
    protected void addSchemas(PrepareLoadStrategy<Number> schemaRegistry) {
        schemaRegistry
                .addSchema(0x01, StringSchema.GBK)              // 车辆VIN
                .addSchema(0x02, NumberSchema.BYTE_INT)         // 车辆类型
                .addSchema(0x03, StringSchema.GBK)              // 车牌号码
                .addSchema(0x04, NumberSchema.DWORD_LONG);      // 车辆总质量
    }
}

// 2. 可充电储能系统信息转换器  
public class ChargeableSubsysConverter extends MapSchema<Number, Object> {
    public ChargeableSubsysConverter() {
        super(NumberSchema.BYTE_INT, 1);  // 系统编号1字节，编码长度1字节
    }

    @Override
    protected void addSchemas(PrepareLoadStrategy<Number> schemaRegistry) {
        schemaRegistry
                .addSchema(1, StringSchema.GBK)   // 第1个子系统编码
                .addSchema(2, StringSchema.GBK)   // 第2个子系统编码
                .addSchema(3, StringSchema.GBK);  // 第3个子系统编码
    }
}

// 3. 使用示例
@Field(converter = VehicleInfoConverter.class, desc = "车辆基本信息")
private Map<Integer, Object> vehicleInfo;

@Field(converter = ChargeableSubsysConverter.class, desc = "可充电储能系统编码")  
private Map<Integer, String> subsysCodes;
```

### 技术优势

1. **类型安全**: 泛型`MapSchema<K, V>`确保编译时类型检查
2. **动态映射**: 基于ID值动态选择数据结构和解析规则
3. **版本兼容**: 支持同一字段在不同协议版本使用不同转换器
4. **扩展性**: 通过继承MapSchema轻松添加新的转换器
5. **性能优化**: 预注册Schema避免运行时反射开销

### 与lengthExpression的选择建议

| 场景 | 推荐方案 | 原因 |
|------|---------|------|
| 简单条件字段 | `lengthExpression` | 表达式简洁，性能好 |
| 复杂映射关系 | `converter` | 类型安全，可维护性好 |
| 多版本协议支持 | `converter` | 更好的版本隔离 |
| 动态数据结构 | `converter` | 支持运行时类型选择 |

## 最佳实践

1. **字段顺序**：按协议文档顺序定义，使用`index`参数调整
2. **版本管理**：相同版本字段分组，通用字段在前
3. **内部类设计**：优先使用静态内部类，避免循环引用
4. **错误处理**：使用converter处理复杂逻辑，避免复杂表达式
5. **测试验证**：每个消息类都要有完整的序列化/反序列化测试
6. **Converter选择**：复杂映射用converter，简单条件用lengthExpression

---

*基于JT808-server项目实践总结，用于GBT32960协议开发参考*