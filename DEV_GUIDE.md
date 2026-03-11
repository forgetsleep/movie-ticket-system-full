# 电影购票系统开发指南

## 开发新功能标准流程

### 1. 后端功能开发

```bash
# 切换到main并更新
git checkout main
git pull

# 创建功能分支
git checkout -b feature/backend/新功能名称

# 开发流程
# 1. 创建 Entity -> DTO -> VO
# 2. 创建 Mapper
# 3. 创建 Service 接口和实现
# 4. 创建 Controller
# 5. 编写单元测试

# 提交代码
git add backend/src/main/java/com/movie/controller/YourController.java
git commit -m "feat(backend): 添加XX功能

- 实现XX接口
- 添加参数验证
- 完善异常处理"

# 推送
git push -u origin feature/backend/新功能名称
```

### 2. 前端功能开发

```bash
# 创建前端功能分支
git checkout -b feature/frontend/新功能名称

# 开发流程
# 1. 在 api/ 创建API接口文件
# 2. 在 views/ 创建页面组件
# 3. 在 components/ 创建可复用组件
# 4. 更新 router/ 路由配置
# 5. 更新 store/ 状态管理

# 提交
git add frontend/src/
git commit -m "feat(frontend): 添加XX页面

- 实现XX页面UI
- 集成后端API
- 添加加载和错误处理"

git push -u origin feature/frontend/新功能名称
```

### 3. Bug修复流程

```bash
# 创建修复分支
git checkout -b bugfix/问题描述

# 修复问题...

# 提交
git add .
git commit -m "fix(module): 修复XX问题

问题描述：XXX
原因分析：XXX
解决方案：XXX"

git push -u origin bugfix/问题描述
```

### 4. 数据库变更流程

```bash
# 1. 编写SQL迁移脚本
backend/src/main/resources/db/migration/V20260311__add_xxx_table.sql

# 2. 在本地测试
mysql -u root movie_ticket_system < backend/src/main/resources/db/migration/V20260311__add_xxx_table.sql

# 3. 提交
git add backend/src/main/resources/db/migration/
git commit -m "feat(db): 添加XXX表

- 创建xxx表
- 添加索引
- 迁移现有数据"

git push -u origin feature/db-xxx-table
```

## 提交前检查清单

- [ ] 代码已本地测试通过
- [ ] 没有敏感信息（密码、密钥）
- [ ] 提交信息格式正确
- [ ] 没有调试代码（console.log、print）
- [ ] 代码已格式化
- [ ] 必要的注释已添加
- [ ] SQL脚本已测试

## 常用Git别名配置

在 ~/.gitconfig 中添加：

```ini
[alias]
    st = status
    co = checkout
    br = branch
    ci = commit
    lg = log --graph --oneline --all --decorate
    unstage = reset HEAD --
    last = log -1 HEAD
```

使用示例：
```bash
git st          # git status
git co main     # git checkout main
git lg          # 查看漂亮的日志
```
