# 萌宠之家 · 宠物服务平台

面向宠物门店的宠物服务平台：宠物理发、上门洗澡、宠物美容、宠物寄养、狗粮零食、宠物用品，以及短信登录、优惠券秒杀、达人探店、关注 Feed 流、附近门店 GEO、签到和 UV 统计。

## 项目结构

```text
cat/
├── pet-services/                 Spring Boot 后端（Maven 多模块）
│   ├── pet-common/               通用工具、常量、异常、属性
│   ├── pet-pojo/                 DTO / VO / Entity
│   └── pet-server/               管理端与用户端接口
├── mp-weixin/mp-weixin/          微信小程序（原生编译产物 + 新增宠物社区页面）
└── vue/nginx-1.20.2/
    ├── conf/nginx.conf           管理端/API/WebSocket/宠物社区代理
    └── html/sky/                 管理端 SPA、宠物主题样式、社区运营中心
```

后端目录、Maven 模块与 Java 包统一使用宠物服务命名：`pet-services`、`pet-common`、`pet-pojo`、`pet-server`、`com.pet`。核心领域类为 `PetServiceItem`（服务项目）、`PetCarePackage`（服务套餐）、`PetCareOption`（服务选项）和 `PetCategory`（服务分类）。为兼容现有管理端和小程序，HTTP 接口路径与数据库表名保持不变。

## 功能清单

### 原有团购/订单能力（宠物主题数据）

- 管理端：工作台、数据统计、分类管理、服务项目管理、套餐管理、订单管理、员工管理
- 用户端：微信登录、服务浏览、购物车、下单、订单历史、再来一单、地址管理
- 数据统计：营业额、用户、订单、销量 Top10、数据概览、Excel 运营报表
- 管理端扫码/管理接口路径保持原有 `/admin/**`，用户端保持 `/user/**`

### 新增宠物社区功能（`/pet/**`）

- **短信登录**：`POST /pet/user/code`、`POST /pet/user/login`、`POST /pet/user/logout`、`GET /pet/user/me`
  - 验证码保存在 Redis，手机号首次登录自动注册
  - 开发环境 `sky.sms.demo-return-code=true` 时，验证码会放到响应 `data` 中方便小程序自动填入
- **Redis 封装与门店缓存**：`CacheClient`、`RedisIdWorker`、`SimpleRedisLock`，门店更新后删除 Redis 缓存
- **秒杀优惠券**：`/pet/voucher/**`、`/pet/voucher-order/seckill/{id}`、`/pet/voucher-order/seckill-sync/{id}`
  - Lua 原子校验库存/一人一单
  - Redis Stream 异步秒杀、消费组 `g1`、pending-list 兜底
  - Redisson 锁、SimpleRedisLock + Lua 安全释放
  - `stock > 0` 条件扣减，防止库存超卖
- **达人探店**：`/pet/blog/**`
  - 发布/查看/点赞/取消点赞/热门榜/点赞用户榜
  - Redis ZSet 存储点赞和粉丝收件箱
- **关注与 Feed**：`/pet/follow/**`
  - 关注/取关、共同关注、Feed 收件箱、`lastId + offset` 滚动分页
- **附近门店 GEO**：`/pet/shop/**`
  - 12 家宠物门店演示坐标，支持 `x/y` 距离排序和 `POST /pet/shop/geo/import`
- **签到 BitMap**：`POST /pet/user/sign`、`GET /pet/user/sign/count`
- **UV HyperLogLog**：`/pet/stats/uv/**`
- **Redis 能力演示**：`/pet/redis-demo/id`、`/pet/redis-demo/lock/reentrant`、`/pet/redis-demo/lock/multi`、`/pet/redis-demo/lock/lua`

## 数据库

数据库名：`sky_take_out`（MySQL 8）

初始化脚本位于 `pet-services/pet-server/src/main/resources/db/`：

| 文件 | 说明 |
|---|---|
| `pet_service_data.sql` | 宠物服务分类、24 个服务/商品、5 个套餐、14 天演示订单 |
| `pet_community_data.sql` | 宠物社区扩展表：`tb_user`、`tb_shop`、`tb_voucher`、`tb_blog`、`tb_follow` 等及宠物主题种子数据 |

首次运行按顺序执行这两个脚本即可；脚本会重建对应业务表，执行前请确认是否需要备份已有数据。

## 后端启动

1. 确保 MySQL、Redis 可访问；
2. 将 `pet-services/pet-server/src/main/resources/application-dev.example.yml` 复制为 `application-dev.yml`，填写本机 MySQL、Redis 和需要的第三方密钥；
3. 在 `pet-services` 目录执行：

```bash
mvn clean compile
mvn -pl pet-server spring-boot:run
```

默认端口 `8080`。

> 本地演示配置 `sky.pay.demo-mode: true` 时不调用真实微信支付，会直接把订单置为已支付并让小程序轮询支付状态；生产环境请改为 `false` 并配置有效的微信支付证书。

## 管理端

```bash
cd vue/nginx-1.20.2
nginx.exe
```

访问 `http://localhost`，管理员账号密码为数据库 `employee` 表初始化数据（默认演示 `admin / 123456`）。

- 侧边栏「🐾 萌宠社区」进入 `pet-admin.html` 运营中心（门店、优惠券、探店、UV）
- 管理端与服务图片支持点击全屏查看/切换/缩放查看器
- 宠物主题样式文件：`html/sky/css/pet-theme.css`、`pet-ui-enhance.css`

## 小程序

用微信开发者工具导入 `mp-weixin/mp-weixin` 目录，修改 `common/vendor.js`（或 `common/pet-api.js`）中的 `baseUrl` 为可访问的后端地址后重新编译。

- 首页与「我的」均有萌宠社区入口
- 新增页面：
  - `pages/petCommunity/index`：社区总入口（探店/附近门店/优惠券/关注动态/签到）
  - `pages/petLogin/index`：短信登录/注册
  - `pages/petBlogEdit/index`：发布探店笔记、上传图片
  - `pages/petBlogDetail/index`：笔记详情、点赞、关注、图片全屏预览

## 说明

- 仓库不包含 `application-dev.yml`、证书私钥和真实第三方密钥，请使用示例配置填写；
- 秒杀/发券等新增接口用于课程演示，正式环境请为管理接口补充管理员鉴权、限流并替换模拟短信为真实短信服务；
- 本地运行的 Redis 容器由虚拟机提供时，需要先启动 Redis 虚拟机，再启动 Spring Boot。
