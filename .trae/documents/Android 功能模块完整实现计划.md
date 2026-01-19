# Android 应用功能模块完整实现计划

本计划旨在将微信小程序的所有核心业务逻辑完整迁移至 Android 平台，采用 MVVM 架构和 Room 数据库确保代码的健壮性与可维护性。

## 1. 基础设施搭建 (Infrastructure)
### 1.1 依赖管理
- 添加 `Room` (数据库), `Lifecycle` (ViewModel/LiveData), `Gson` (JSON解析) 依赖。
### 1.2 数据库层 (Room Database)
- 创建 `AppDatabase`: 统一管理所有模块的数据表。
- 创建 `Converters`: 处理 Date 与 Long/String 的类型转换。

## 2. 功能模块实现 (Feature Implementation)

### 2.1 到期 & 使用成本 (Breakeven)
- **数据模型**: `Goods` (物品实体，包含价格、购买日、保质期、ROI周期等)。
- **业务逻辑**:
  - `calcRoi()`: 计算日均成本和回本进度。
  - `checkExpire()`: 计算过期剩余天数。
- **UI**: 
  - `BreakevenFragment`: 物品列表展示。
  - `AddGoodsFragment`: 添加/编辑物品表单。

### 2.2 纪念日 (Anniversary)
- **数据模型**: `AnniversaryEvent` (事件实体，包含日期、标题、重要性)。
- **业务逻辑**:
  - `DateUtils`: 移植 `calcEventDays`，计算目标日期距离今天的天数。
  - `EmotionUtils`: 移植 `getEventEmotion`，根据天数返回对应的情绪文案。
- **UI**: `AnniversaryFragment` 展示倒数日列表，按重要性排序。

### 2.3 身体记录 (Health)
- **数据模型**: `WeightRecord` (体重记录), `UserProfile` (用户档案)。
- **业务逻辑**:
  - `MetricsManager`: 计算 BMI 和体脂率 (Body Fat)。
  - `StreakManager`: 计算连续记录天数。
  - `DualSystem`: 模拟双人互动逻辑 (点赞/留言)。
- **UI**: `HealthFragment`，包含自定义 `TrendChartView` 绘制体重曲线。

### 2.4 我的厨房 (Kitchen)
- **数据模型**: `Dish` (菜品), `MenuCategory` (分类)。
- **业务逻辑**:
  - 菜单管理：增删改查。
  - 分类过滤：按热菜、凉菜等筛选显示。
- **UI**: `KitchenFragment` 展示菜单列表和分类侧边栏。

## 3. UI 整合与导航
- 在 `PortalFragment` 中配置各模块的点击跳转事件。
- 确保所有 Fragment 均可通过底部导航或返回键正确交互。

## 4. 测试计划
- 编写单元测试验证核心算法 (如 BMI 计算、日期差计算) 的正确性。
