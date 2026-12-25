# 校友管理与服务平台 Alumni Platform

校友管理平台包含 Spring Boot 后端、Vue 管理端与微信小程序。面向校友、学校管理人员及企业等角色。

## 功能
- 校友认证、组织及交流
- 活动报名与签到、内容发布、企业与招聘
- 积分获取、兑换订单、取消退回、审核及反馈
- 校友目录、返校预约与权限管理

## 运行
1. 准备 Java 17、Maven、Node.js、MySQL，创建 `alumni_platform` 数据库。
2. 设置 `ALUMNI_DB_URL`、`ALUMNI_DB_USERNAME`、`ALUMNI_DB_PASSWORD`，按需设置微信小程序的自有应用凭据环境变量。
3. `cd backend && mvn spring-boot:run`。
4. `cd admin-web && npm install && npm run dev`。
5. 微信开发者工具导入 `mini-program`，使用自己的 AppID 与后端地址。

公开版未包含本地数据库数据、私有应用配置或运行日志。
