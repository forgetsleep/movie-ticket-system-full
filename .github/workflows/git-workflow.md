# 电影购票系统 - Git工作流程

## 分支命名规范

### 功能开发
- `feature/user-center` - 用户中心功能
- `feature/payment-alipay` - 支付宝支付
- `feature/admin-dashboard` - 管理后台
- `feature/movie-recommendation` - 电影推荐

### Bug修复
- `bugfix/seat-selection-timer` - 修复选座计时器
- `bugfix/review-like-bug` - 修复影评点赞

### 紧急修复
- `hotfix/security-vulnerability` - 安全漏洞修复
- `hotfix/crash-production` - 紧急生产问题修复

## 提交信息规范

### 格式
<类型>(<范围>): <简短描述>

### 类型
- feat: 新功能
- fix: Bug修复
- docs: 文档更新
- style: 代码格式调整
- refactor: 重构
- test: 测试相关
- chore: 构建/工具链

### 示例
feat(user): 添加用户注册功能
fix(order): 修复订单支付超时问题
docs(readme): 更新安装说明
