# 隐私政策 — SlabGauge

**生效日期：** 2026 年 12 月 27 日  
**开发者：** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**联系邮箱：** maanindersinghsidhu@gmail.com

## 1. 本地优先的卡片测量
SlabGauge 在您的设备本地执行所有四轴边框居中计算、角部/表面瑕疵评级、ROI 数学计算以及 Room 卡册存储。核心功能无需账号或互联网连接。

## 2. 相机与照片访问
相机访问权限（`android.permission.CAMERA`）与相册图片仅严格用于在四轴激光居中画布中显示您选择的卡片。除非您主动运行 Pro AI 闪卡版别与角部筛查，否则图片始终保留在本地设备上。

## 3. 可选的 Google 登录、云同步与 Gemini AI 逻辑 (Pro)
如果您选择使用 Google 账号登录并启用 SlabGauge Pro 云端同步，您的卡册条目将安全存储在您私有的、租户隔离的 Cloud Firestore 数据库（`fleet-03-maani` / `slab-gauge`）中。当您触发 AI 筛查时，所选卡片画面与您的可选备注将被发送至 Firebase AI Logic（`gemini-2.5-flash`），其目的仅限于识别闪卡版别及评估表面/角部风险。

## 4. 订阅与计费
应用内订阅与永久买断授权由 Google Play 结算（Google Play Billing）安全处理。SlabGauge 绝不收集或存储任何支付卡号。

## 5. 数据删除
您可随时在应用内删除单张卡片或 ROI 记录，亦可通过 maanindersinghsidhu@gmail.com 联系我们以请求删除账号及云端数据。
