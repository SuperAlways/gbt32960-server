# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with the GBT32960 refactoring project.

## 项目概述

GBT32960是中国新能源汽车远程监测协议的服务端实现，基于JT808参考架构进行重构。项目采用模块化设计，使用netmc框架提供高性能TCP服务，使用protostar进行协议序列化，实现GBT32960-2016和GBT32960-2025双版本支持。

## 开发命令

### 构建和测试
```bash
# 编译整个项目
mvn clean compile

# 打包项目
mvn clean package

# 运行测试（项目中测试默认跳过）
mvn test -DskipTests=false

# 安装到本地仓库
mvn clean install

# 编译指定模块
mvn clean compile -pl GBT32960-protocol
mvn clean compile -pl GBT32960-netmc
mvn clean compile -pl GBT32960-server
mvn clean compile -pl commons

# 运行应用（开发环境）
cd GBT32960-server && mvn spring-boot:run
```

### 调试和测试
```bash
# 运行netmc框架测试
cd GBT32960-netmc && mvn test -Dtest=QuickStart -DskipTests=false

# 运行协议解码测试
cd GBT32960-protocol && mvn test -Dtest=GBTMessageDecoderTest -DskipTests=false

# 压力测试
cd GBT32960-netmc && mvn test -Dtest=StressTest -DskipTests=false

# 使用发包工具测试（项目根目录下的发包工具.exe）
```

## 项目架构设计

### 模块结构
```
GBT32960-server/
├── commons/                    # 公共工具模块
├── GBT32960-netmc/            # netmc网络框架模块
├── GBT32960-protocol/         # GBT32960协议实现模块
├── GBT32960-server/          # 主应用服务模块
└── 协议文档/                  # GBT32960协议标准文档
```

### 技术栈
- **Java 17**: 基础运行环境
- **Spring Boot 3.3.10**: 应用框架
- **Netty 4.1.119**: 网络通信框架
- **protostar**: 字节流序列化框架（来自JT808项目）
- **netmc**: 基于Netty的MVC框架（来自JT808项目）
- **MyBatis Plus 3.5.10**: 数据持久化
- **Maven**: 项目构建工具

## GBT32960协议实现

### 协议基础类设计
```java
// GBTMessage.java - 协议基础消息类
@Field(length = 1, desc = "命令标识")
protected int messageId;

@Field(length = 1, desc = "应答标识") 
protected int responseTag;

@Field(length = 17, charset = "ASCII", desc = "唯一识别码")
protected String clientId;

@Field(length = 1, desc = "数据单元加密方式")
protected int encryptionType;

@Field(length = 2, desc = "数据单元长度")
protected int payloadLength;
```

### 多版本支持机制
```java
// 支持GBT32960-2016和GBT32960-2025两个版本
public enum VersionType {
    V2016(0x2016, 0),
    V2025(0x2025, 1);
    
    private final int protocolVersion;
    private final int value;
}
```

### 消息编解码器
- **GBTMessageDecoder**: 使用protostar进行协议解码
- **GBTMessageEncoder**: 使用protostar进行协议编码
- **SchemaManager**: 管理多版本协议Schema

## netmc框架集成

### 服务端配置
```java
// 基于netmc的TCP服务器
@Endpoint
public class MessageManager {
    
    @Mapping(types = 0x01, desc = "登入")
    public void login(GBTMessage message, Session session) {
        // 处理登入消息
    }
    
    @AsyncBatch(maxElements = 1000, maxWait = 3000)
    @Mapping(types = 0x02, desc = "实时信息上报")  
    public void realtimeData(List<GBTMessage> messages) {
        // 批量处理实时数据
    }
}
```

### 消息路由机制
- **@Endpoint**: 标记消息处理端点
- **@Mapping**: 消息类型路由映射
- **@AsyncBatch**: 异步批处理支持

## 协议数据结构

### 实时数据类型
```java
// V2016版本实时数据类型
public enum RealTimeTypeV2016 {
    VEHICLE(0x01, "整车数据"),
    ENGINE(0x02, "驱动电机数据"), 
    BATTERY_VOLTAGE(0x03, "燃料电池数据"),
    // ...
}

// V2025版本实时数据类型  
public enum RealTimeTypeV2025 {
    VEHICLE(0x01, "整车数据"),
    ENGINE(0x02, "驱动电机数据"),
    BATTERY_PACK_VOLTAGE(0x03, "动力电池包电压数据"),
    // ...
}
```

### 数据转换器
- **RealTimeConverterV2016**: 2016版本数据转换
- **RealTimeConverterV2025**: 2025版本数据转换

## 公共组件设计

### commons模块功能
- **APICode**: 统一API响应码
- **R**: 统一响应结果包装
- **DateUtils**: 日期时间工具
- **EncryptUtils**: 加密解密工具
- **JsonUtils**: JSON序列化工具
- **CoordTransform**: 坐标转换工具

### Spring集成组件
- **BaseConfig**: 基础配置类
- **ExceptionController**: 全局异常处理
- **SSEService**: Server-Sent Events服务

## 性能优化特性

### 内存管理
- 使用Netty的PooledByteBufAllocator进行内存池管理
- ByteBuf零拷贝操作减少内存分配
- 协议Schema缓存机制

### 并发处理
- 基于Reactor的异步处理
- @AsyncBatch批处理优化
- Session管理和连接池

### 网络优化
- TCP长连接管理
- 心跳保活机制
- 消息分帧和粘包处理

## 开发规范

### 协议消息开发
1. 继承GBTMessage基类
2. 使用@Field注解定义字段序列化
3. 支持version参数实现多版本兼容
4. 实现对应的@Mapping处理方法

### 版本兼容处理
1. 在@Field注解中指定version参数
2. 使用不同的转换器处理版本差异
3. 通过VersionType枚举管理版本信息

### 测试开发
1. 编写单元测试验证协议解析
2. 使用发包工具进行集成测试
3. 进行压力测试验证性能指标

## 配置文件

### application.yml
```yaml
# 服务端口配置
server:
  port: 8080

# netmc TCP服务配置  
netmc:
  tcp:
    port: 7611
    boss-thread: 1
    worker-thread: 8
```

### log4j2.xml
日志配置文件，支持多级别日志输出和文件轮转。

## 协议文档参考

项目包含完整的GBT32960协议标准文档：
- `32960_1-2016-gbt-cd-300.pdf`: 2016版本第1部分
- `32960_2-2016-gbt-cd-300.pdf`: 2016版本第2部分  
- `32960_3-2016-gbt-cd-300.pdf`: 2016版本第3部分
- `GBT+32960.3-2025.pdf`: 2025版本标准

### GB/T 32960.1-2016 协议核心架构理解

#### 系统三层架构
```
公共平台 (Public Platform)
    ↑ (平台交换通信协议 - 遵循GB/T32960.3)
企业平台 (Enterprise Platform)  
    ↑ (车与平台通信协议 - 可自定义)
车载终端 (On-board Terminal)
```

#### 核心组件功能定义

**车载终端 (On-board Terminal)**
- 安装在电动汽车上，采集整车及系统部件关键状态参数
- 数据采集频率不得低于公共平台要求的发送频率
- 发送数据到企业平台（可使用企业自定义协议）

**企业平台 (Enterprise Platform)**  
- 与车载终端通信，可使用企业自定义协议
- 必须具备车辆故障监控和安全报警功能
- 根据安全隐患严重程度进行分级管理
- 定期向公共平台上报故障和报警的处置措施、进度和结果
- 采集数据必须包含公共平台需要的所有参数

**公共平台 (Public Platform)**
- 国家、地方政府或指定机构建立的监管平台
- 具备企业信息录入及维护功能
- 从企业平台获取车辆运行数据进行监管分析
- 支持数据传输加密处理
- 具备平台间数据交换功能

#### 数据交互协议要求
1. **车载终端 → 企业平台**: 可采用企业自定义通信协议
2. **企业平台 → 公共平台**: 必须按照GB/T32960.3标准协议
3. **公共平台 ↔ 公共平台**: 具备标准化数据交换功能

#### 特殊数据要求 - 3级故障处理
当车辆出现GB/T32960.3规定的**3级故障或报警**时，企业平台必须具备提供：
- 动力蓄电池单体电池电压数据
- 各个电池包探针温度数据
- 确保故障相关数据的完整性

#### 适用车型范围
- 纯电动汽车
- 插电式混合动力电动汽车  
- 燃料电池电动汽车

#### 开发实现关键点
1. **数据完整性**: 确保故障相关数据完备，特别是3级故障时的电池数据
2. **分级管理**: 建立完善的故障分级和处置机制
3. **双协议支持**: 企业平台既要支持自定义协议（与车载终端），又要支持标准协议（与公共平台）
4. **频率保证**: 数据采集和传输频率满足公共平台要求
5. **加密支持**: 平台间数据传输支持加密处理
6. **监管合规**: 确保数据上报和处置流程符合监管要求

### GB/T 32960.2-2016 车载终端技术规范理解

#### 车载终端设备类型
```
集成式车载终端 (Integrated On-board Terminal)
├── 集成在车辆其他装置或系统中
└── 与车载系统紧密集成，节省空间

单体式车载终端 (Independent On-board Terminal)  
├── 独立设计的装置或系统
└── 独立部署，便于维护和升级
```

#### 核心功能要求实现

**1. 时间同步和精度管理**
```java
// 时间精度要求：与标准时间相比24小时内误差≤±5s
@Component
public class TimeManager {
    private final long MAX_TIME_DEVIATION = 5000; // 5秒毫秒数
    
    public void validateTimeAccuracy() {
        // 校时逻辑，确保时间精度
    }
}
```

**2. 数据采集频率控制**
```java  
// 实时数据采集频次不应低于1次/s
@Scheduled(fixedRate = 1000) // 1秒采集一次
public void collectRealTimeData() {
    // 按照GB/T32960.3要求采集实时数据
}
```

**3. 数据存储策略**
```java
// 存储间隔要求：
// - 正常情况：最大30s间隔保存数据
// - 3级报警时：最大1s间隔保存数据
public class DataStorage {
    private static final int NORMAL_STORAGE_INTERVAL = 30000; // 30秒
    private static final int ALARM_LEVEL3_INTERVAL = 1000;    // 1秒
    
    // 存储容量要求：至少7天的实时数据
    private static final int MIN_STORAGE_DAYS = 7;
}
```

**4. 独立运行能力**
```java
// 外部供电断开后仍需运行≥10分钟
public class PowerManagement {
    private static final long BACKUP_RUNTIME_MS = 10 * 60 * 1000; // 10分钟
    
    public void handlePowerFailure() {
        // 启用备用电源，保障数据上传
    }
}
```

#### 性能指标要求

**1. 电气适应性能**
```yaml
# 工作电压范围
voltage_ranges:
  12v_system:
    min: 9V
    max: 16V
  24v_system:
    min: 18V  
    max: 32V

# 启动时间要求
startup_time:
  max: 120s  # 从加电到实现数据采集
```

**2. 环境适应性能**  
```yaml
# 温度范围要求
temperature:
  working_range: -30°C ~ +70°C
  storage_range: -40°C ~ +85°C
  
# 可靠性要求
reliability:
  service_life: ≥5年
```

#### 电磁兼容性能要求

**关键EMC测试项目：**
- 沿电源线电瞬态传导抗扰度：符合GB/T21437.2-2008
- 耦合电瞬态发射抗扰度：符合GB/T21437.3-2012  
- 辐射抗扰度：符合GB/T17619-1998
- 静电放电抗扰度：接触放电±6kV，空气放电±15kV
- 辐射发射限值：符合GB/T18655-2010

#### 数据安全要求

**1. 数据加密**
```java
// 存储和传输数据必须支持加密
public class DataSecurity {
    // 加密数据要求：完整性、准确性、不可否认性
    public EncryptedData encryptData(byte[] rawData) {
        // 实现数据加密逻辑
    }
}
```

**2. 数据补发机制**
```java
// 通信异常时的数据补发策略
public class DataRetransmission {
    public void handleCommunicationFailure() {
        // 1. 将数据存储到本地存储介质
        // 2. 等待通信恢复
        // 3. 按GB/T32960.3要求进行数据补发
    }
}
```

#### 测试验证方法

**1. 功能测试**
- 按照4.2功能要求逐项验证
- 时间精度测试、数据采集频率测试
- 存储容量和循环覆盖测试

**2. 环境适应性测试**  
- 高低温工作和存储测试
- 振动冲击测试
- 外壳防护等级测试

**3. 电磁兼容测试**
- EMI/EMC全项目测试
- 汽车电子环境适应性测试

#### 开发集成要点

**1. 与企业平台通信**
```java
// 车载终端与企业平台可使用企业自定义协议
@Endpoint
public class TerminalCommunication {
    
    @Mapping(types = 0x01, desc = "终端登录")
    public void terminalLogin(GBTMessage message, Session session) {
        // 处理终端登录，支持远程注册和激活
    }
    
    @Mapping(types = 0x02, desc = "实时数据上报")
    public void realTimeDataReport(GBTMessage message) {
        // 实时数据上报到企业平台
    }
}
```

**2. 远程控制功能**
```java  
// 支持远程自检、查询、参数设置、升级
public class RemoteControl {
    public void remoteSelfCheck() { /* 远程自检 */ }
    public void remoteQuery() { /* 远程查询 */ }  
    public void remoteParameterSetting() { /* 远程参数设置 */ }
    public void remoteUpgrade() { /* 远程升级 */ }
}
```

**3. 可靠性保障**
```java
// 温度交变耐久寿命试验（附录A）
public class ReliabilityTest {
    // 使用Coffin-Manson加速模型进行寿命验证
    // 确保设备满足≥5年使用寿命要求
}
```

### GB/T 32960.3-2016 通信协议及数据格式理解

#### 报文结构完整定义

**基础数据包结构 (6.2节)**
```
## 数据字节索引说明 ##
起始符 [0-1]  命令标识 [2]  应答标志 [3]  唯一识别码 [4-20]  加密方式 [21]  数据长度 [22-23]  数据单元 [24-n]  校验码 [n+1]

字段详细说明：
- 起始符：固定为"##"(0x23,0x23)
- 命令单元：[命令标识][应答标志] - 见表3详细定义
- 唯一识别码：车辆数据时使用VIN码(17字节)，其他数据使用自定义编码
- 数据加密方式：0x01不加密 0x02=RSA加密 0x03=AES128加密
- 数据单元长度：数据单元总字节数(0~65531)
- 校验码：BCC异或校验，从命令单元第一字节开始到校验码前一字节
```

#### 核心消息交互流程

**1. 连接建立和登入流程 (5.1节)**
```java
// 平台登入流程
@Component  
public class PlatformConnection {
    
    // 1. 客户端发起连接登入
    public void initiateLogin() {
        // 客户端平台发送登入信息(0x05)进行身份识别
        // 服务端平台校验并返回成功(0x01)或错误应答(0x02/0x03)
    }
    
    // 2. 连接重试机制
    public void handleLoginRetry() {
        // 规定时间内未收到应答，每隔1min重新登入
        // 连续3次登入无应答，间隔30min后继续重新链接
        // 链接成功前存储的数据重新上报
    }
}
```

**2. 实时信息上报流程 (5.2节)**
```java
// 实时数据上报处理
@Endpoint
public class RealTimeDataHandler {
    
    @Mapping(types = 0x02, desc = "实时信息上报")
    public void handleRealTimeData(GBTMessage message, Session session) {
        // 服务端校验：校验正确时做正确应答
        // 校验错误时做错误应答，客户端重发(每隔1min，失败3次后不再发送)
    }
    
    // 数据拼装要求：根据7.2.3完成以下数据拼装
    public void assembleRealTimeData() {
        // 必需数据：驱动电机、整车、燃料电池、发动机、车辆位置、极值、报警
        // 可选数据：平台交换数据、用户自定义数据
    }
    
    // 上报频率控制
    @Scheduled(fixedDelay = 30000) // 最大30s周期
    public void scheduleDataReport() {
        // 正常时：信息上报周期最大不超过30s
        // 3级报警时：上报故障发生时间点前后30s数据，采样周期≤1s
        // 故障发生前数据以补发形式传输
    }
}
```

#### 详细命令单元定义

**命令标识映射表 (6.3.1节)**
```java
public enum MessageId {
    // 上行消息(客户端->服务端)
    VEHICLE_LOGIN(0x01, "车辆登入"),
    REALTIME_DATA(0x02, "实时信息上报"), 
    RETRANSMISSION_DATA(0x03, "补发信息上报"),
    VEHICLE_LOGOUT(0x04, "车辆登出"),
    PLATFORM_LOGIN(0x05, "平台登入"),
    PLATFORM_LOGOUT(0x06, "平台登出"),
    
    // 下行消息(服务端->客户端) - 预留0x80-0xBF
    // 自定义消息 - 预留0xC0-0xFE
}
```

**应答标志处理 (6.3.2节)**
```java
public enum ResponseFlag {
    SUCCESS(0x01, "成功"),
    ERROR(0x02, "错误"), 
    VIN_DUPLICATE(0x03, "VIN重复"),
    COMMAND(0xFE, "命令包标志");
    
    // 应答处理逻辑：
    // - 主动发起方应答标志为0xFE(表示命令包)
    // - 被动接收方应答标志不是0xFE时，此包为应答包
    // - 服务端发送应答时：变更应答标志，保留报文时间，删除其余内容，重新计算校验
}
```

#### 数据单元格式详解

**车辆登入报文 (7.1节)**
```java
@Message(id = 0x01, desc = "车辆登入")
public class VehicleLogin extends GBTMessage {
    
    @Field(length = 6, desc = "数据采集时间")
    private byte[] dataTime;           // 年月日时分秒(BCD码)
    
    @Field(length = 2, desc = "登入流水号") 
    private int serialNumber;          // 1-65531循环累加，天为周期
    
    @Field(length = 20, desc = "ICCID")
    private String iccid;              // SIM卡ICCID号(终端获取，不可人为修改)
    
    @Field(length = 1, desc = "可充电储能子系统数")
    private int batterySystemCount;    // 0-250，多套电池系统混合使用
    
    @Field(length = 1, desc = "可充电储能系统编码长度") 
    private int codeLength;            // 0-50，0表示不上传编码
    
    @Field(lengthExpression = "codeLength * batterySystemCount", desc = "系统编码")
    private String systemCodes;        // 终端从车辆获取的编码值
}
```

**实时信息上报报文 (7.2节)**  
```java
@Message(id = 0x02, desc = "实时信息上报")
public class RealTimeData extends GBTMessage {
    
    @Field(length = 6, desc = "数据采集时间")
    private byte[] dataTime;
    
    // 多个信息体组合(自由拼装)
    @Field(length = 1, desc = "信息类型标志")
    private int infoType;              // 见信息类型标志定义表8
    
    @Field(desc = "信息体内容")
    private Object infoBody;           // 根据infoType不同，长度和数据类型不同
    
    // 信息类型定义
    public enum InfoType {
        VEHICLE_DATA(0x01, "整车数据"),           // 7.2.3.1
        MOTOR_DATA(0x02, "驱动电机数据"),         // 7.2.3.2，停车充电时无需传输 
        FUEL_CELL_DATA(0x03, "燃料电池数据"),     // 7.2.3.3
        ENGINE_DATA(0x04, "发动机数据"),          // 7.2.3.4，停车充电时无需传输
        LOCATION_DATA(0x05, "车辆位置数据"),      // 7.2.3.5
        EXTREME_DATA(0x06, "极值数据"),           // 7.2.3.6  
        ALARM_DATA(0x07, "报警数据"),             // 7.2.3.7
        CUSTOM_DATA(0x80-0xFE, "用户自定义");    // 7.2.3.8
    }
}
```

#### 关键数据结构实现

**整车数据结构 (7.2.3.1节)**
```java
public class VehicleData {
    @Field(length = 1, desc = "车辆状态")
    private int vehicleState;          // 0x01启动 0x02熄火 0x03其他
    
    @Field(length = 1, desc = "充电状态") 
    private int chargeState;           // 0x01停车充电 0x02行驶充电 0x03未充电 0x04充电完成
    
    @Field(length = 1, desc = "运行模式")
    private int driveMode;             // 0x01纯电 0x02混动 0x03燃油
    
    @Field(length = 2, desc = "车速")
    private int speed;                 // 0-2200(0-220km/h)，最小单元0.1km/h
    
    @Field(length = 4, desc = "累计里程")
    private long totalMileage;         // 0-9999999(0-999999.9km)，最小单元0.1km
    
    @Field(length = 2, desc = "总电压") 
    private int totalVoltage;          // 0-10000(0-1000V)，最小单元0.1V
    
    @Field(length = 2, desc = "总电流")
    private int totalCurrent;          // 0-20000(偏移1000A，-1000A~+1000A)，最小单元0.1A
    
    @Field(length = 1, desc = "SOC")
    private int soc;                   // 0-100(0%-100%)，最小单元1%
    
    @Field(length = 1, desc = "DC-DC状态")
    private int dcDcState;             // 0x01工作 0x02断开
    
    @Field(length = 1, desc = "挡位")  
    private int gear;                  // 挡位定义见附录A.1
    
    @Field(length = 2, desc = "绝缘电阻")
    private int insulationResistance;  // 0-60000(0-60000kΩ)，最小单元1kΩ
    
    @Field(length = 2, desc = "预留")
    private int reserved;
}
```

**报警数据结构 (7.2.3.7节)**
```java
public class AlarmData {
    @Field(length = 1, desc = "最高报警等级")
    private int maxAlarmLevel;         // 0无故障 1=1级 2=2级 3=3级(最高)
    
    @Field(length = 4, desc = "通用报警标志")
    private int generalAlarmFlag;      // 32位标志位，详见表18定义
    
    @Field(length = 1, desc = "可充电储能装置故障总数")
    private int batteryFaultCount;     // N1个故障，0-252
    
    @Field(length = "batteryFaultCount * 4", desc = "电池故障代码列表")
    private int[] batteryFaultCodes;   // 厂商自行定义扩展
    
    @Field(length = 1, desc = "驱动电机故障总数") 
    private int motorFaultCount;       // N2个故障，0-252
    
    @Field(length = "motorFaultCount * 4", desc = "电机故障代码列表")
    private int[] motorFaultCodes;     // 厂商自行定义
    
    @Field(length = 1, desc = "发动机故障总数")
    private int engineFaultCount;      // N3个故障，0-252
    
    @Field(length = "engineFaultCount * 4", desc = "发动机故障列表") 
    private int[] engineFaultCodes;    // 厂商自行定义
    
    @Field(length = 1, desc = "其他故障总数")
    private int otherFaultCount;       // N4个故障，0-252
    
    @Field(length = "otherFaultCount * 4", desc = "其他故障代码列表")
    private int[] otherFaultCodes;     // 厂商自行定义
}
```

#### 通信连接管理

**补发机制实现 (5.5节)**
```java
@Component
public class DataRetransmissionManager {
    
    // 补发数据存储(7日内数据)
    public void storeDataForRetransmission() {
        // 数据通信链路异常时，将实时上报数据本地存储
        // 链路恢复后，在发送实时数据的空闲时间完成补发
    }
    
    @Message(id = 0x03, desc = "补发信息上报")  
    public void retransmitStoredData() {
        // 补发数据格式与实时上报相同
        // 标识为补发信息上报(0x03)
        // 补发7日内通信异常期间存储的数据
    }
}
```

**连接断开条件 (5.4节)**
```java
@Component
public class ConnectionManager {
    
    // 服务端断开连接情况
    public void handleServerDisconnection() {
        // 1. TCP连接中断
        // 2. 达到重发次数后仍未收到应答
    }
    
    // 客户端断开连接情况  
    public void handleClientDisconnection() {
        // 1. TCP连接中断
        // 2. TCP连接正常，但达到重发次数后仍未收到应答
    }
}
```

#### 加密和校验处理

**数据加密支持 (6.2节)**
```java
@Component
public class DataEncryption {
    
    public enum EncryptionType {
        NONE(0x01, "数据不加密"),
        RSA(0x02, "RSA算法加密"),
        AES128(0x03, "AES128位算法加密");
    }
    
    // 加密解密流程
    public void processEncryptedData() {
        // 1. 终端加密状态时：客户端先解密，重新加密后发送至服务端
        // 2. 平台间传输无加密需求则无需重新加密
        // 3. 存在加密时：先加密后校验，先校验后解密
    }
}
```

**BCC校验计算 (6.2节)**
```java  
@Component
public class BCCValidator {
    
    public byte calculateBCC(byte[] data, int start, int end) {
        // BCC异或校验算法
        // 校验范围：从命令单元第一字节开始，到校验码前一字节
        byte checksum = 0;
        for (int i = start; i <= end; i++) {
            checksum ^= data[i];
        }
        return checksum;
    }
}
```

#### 开发实现要点

**时间处理 (6.4节)**
```java
@Component  
public class TimeManager {
    
    // 时间格式：采用北京时间(GMT+8)
    public class TimeFormat {
        @Field(length = 1, desc = "年") private int year;     // 0-99
        @Field(length = 1, desc = "月") private int month;    // 1-12  
        @Field(length = 1, desc = "日") private int day;      // 1-31
        @Field(length = 1, desc = "时") private int hour;     // 0-23
        @Field(length = 1, desc = "分") private int minute;   // 0-59
        @Field(length = 1, desc = "秒") private int second;   // 0-59
    }
}
```

**消息处理流程优化**
```java
@Endpoint
public class MessageProcessor {
    
    // 批量处理优化
    @AsyncBatch(maxElements = 1000, maxWait = 3000)
    @Mapping(types = {0x02, 0x03}, desc = "实时和补发数据")
    public void batchProcessRealTimeData(List<GBTMessage> messages) {
        // 批量处理实时数据和补发数据，提升处理性能
    }
    
    // 3级报警特殊处理
    @Mapping(types = 0x02, desc = "实时信息上报")
    public void handleLevel3Alarm(RealTimeData data) {
        if (data.hasLevel3Alarm()) {
            // 3级报警时上报故障发生时间点前后30s数据
            // 采样周期不大于1s，故障前数据以补发形式传输
        }
    }
}
```

## 关键实现要点

### protostar集成优势
- 注解驱动的序列化，代码简洁
- 多版本字段支持，向后兼容
- 高性能字节流处理
- 与Netty ByteBuf无缝集成

### netmc框架优势  
- MVC模式的消息处理
- 异步批处理能力
- Session生命周期管理
- Spring集成支持

### 协议特性处理
- BCC校验码验证
- 数据单元加密支持
- 17位VIN码标识
- 多种数据单元类型支持

## 故障排查

### 常见问题
1. **协议解析失败**: 检查@Field注解配置和字段长度
2. **版本不匹配**: 确认VersionType配置和Schema版本
3. **连接断开**: 检查心跳机制和Session管理
4. **性能问题**: 启用@AsyncBatch批处理和内存池

### 调试技巧
1. 启用protostar的Explain功能查看序列化过程
2. 使用ByteBufUtil.hexDump()查看字节流
3. 开启详细日志级别观察消息流转
4. 使用发包工具模拟真实设备测试