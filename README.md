# 高校实验室设备预约管理系统（MVP+增强版）

前端：Vue3 + Vite + TypeScript + Pinia + Vue Router + Element Plus + ECharts  
后端：Spring Boot 3 + MyBatis-Plus + MySQL + JWT

## 1. 功能覆盖
- 用户与权限：学生/教师/管理员登录注册、个人信息、修改密码、JWT + Refresh Token。
- 学号/工号登录：登录账号统一使用学号/工号（示例：`2205010301`）。
- 资源管理：教师按学科管理自己名下实验室与设备，管理员可全局管理。
- 设备套组：支持套组定义（设备集合）与套组预约。
- 预约流程：
  - 学生仅允许预约实验设备（单台/套组），不可预约实验室。
  - 教师可预约实验室与设备，其中教师预约实验室免审核直接通过。
  - 提交前冲突预检，两级审核（学生设备预约默认教师初审+管理员终审）。
- 签到流程：学生点击生成短时效二维码，扫码后显示签到信息并可确认签到。
- 签到记录：支持按预约ID、时间区间筛选查询。
- 报修流程：学生上报（文本+图片），教师/管理员处理状态流转。
- 保养管理：教师/管理员维护设备保养记录与状态。
- 通知中心：预约流转、签到、报修站内消息。
- 可视化看板：预约趋势、设备使用率、异常数量、审核效率四类图表。

## 2. 学校课时规则（预约时段）
1. 第1课时：08:00-08:45
2. 第2课时：08:55-09:40
3. 第3课时：10:05-10:50
4. 第4课时：11:00-11:45
5. 第5课时：13:20-14:05
6. 第6课时：14:10-14:55
7. 第7课时：15:15-16:00
8. 第8课时：16:05-16:50
9. 第9课时：18:00-18:45
10. 第10课时：18:55-19:40
11. 第11课时：19:50-20:35
12. 第12课时：20:40-21:25

说明：你给出的第10课时原始文本为“18:55-18:40”，系统已按时间顺序处理为“18:55-19:40”。

## 3. 默认演示账号
- 学生：`2205010301 / 123456a`
- 教师：`1203010001 / 123456a`
- 管理员：`1000000001 / 123456a`

## 4. 后端启动
1. 准备 MySQL 8，创建数据库：`lab_booking`
2. 修改后端配置：`backend/src/main/resources/application.yml` 中的数据库账号密码
3. 启动后端
   ```bash
   cd backend
   mvn spring-boot:run
   ```
4. 接口基础地址：`http://localhost:8080`

## 5. 前端启动
```bash
cd frontend
npm install
npm run dev
```
默认地址：`http://localhost:5173`

## 6. 关键接口
- 认证：`POST /api/auth/register`、`/api/auth/login`、`/api/auth/refresh`、`/api/auth/logout`
- 用户：`GET /api/users/me`、`PUT /api/users/me`、`PUT /api/users/me/password`
- 预约：`POST /api/reservations`、`GET /api/reservations/mine`、`PUT /api/reservations/{id}/approve-l1`、`PUT /api/reservations/{id}/approve-l2`
- 预约预检：`POST /api/reservations/conflict-check`
- 实验室空闲查询（教师）：`GET /api/labs/availability`
- 资源管理：`GET /api/equipment-sets`、`POST /api/admin/equipment-sets`、`POST /api/admin/equipments/{id}/status`
- 签到：`POST /api/checkin/token`、`GET /api/checkin/qr/{token}`、`POST /api/checkin/confirm`、`GET /api/checkin/records`
- 报修：`POST /api/repairs`、`PUT /api/repairs/{id}/process`、`GET /api/repairs`
- 保养：`GET /api/maintenances`、`POST /api/maintenances`、`PUT /api/maintenances/{id}/status`

## 7. 已验证
- 后端：`mvn -DskipTests compile`、`mvn -DskipTests package`
- 前端：`npm run build`
