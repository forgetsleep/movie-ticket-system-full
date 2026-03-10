# 电影海报存储说明

## 目录结构

```
static/images/movies/
├── now-showing/          # 正在热映的电影海报
│   ├── the-wandering-earth-2.jpg   # 流浪地球2
│   ├── full-river-red.jpg          # 满江红
│   ├── hidden-blade.jpg            # 无名
│   └── deep-sea.jpg                # 深海
└── coming-soon/         # 即将上映的电影海报
    └── (待添加)
```

## 文件命名规范

- 使用英文文件名（小写，用连字符分隔）
- 格式：`电影英文名.jpg`
- 示例：
  - `the-wandering-earth-2.jpg` - 流浪地球2
  - `full-river-red.jpg` - 满江红
  - `hidden-blade.jpg` - 无名
  - `deep-sea.jpg` - 深海

## 数据库配置

数据库中存储相对路径：
```
/images/movies/now-showing/the-wandering-earth-2.jpg
```

## 访问方式

**前端访问：**
```
http://localhost:8081/api/images/movies/now-showing/the-wandering-earth-2.jpg
```

**后端直接访问：**
```
http://localhost:8080/api/images/movies/now-showing/the-wandering-earth-2.jpg
```

## 添加新电影海报

### 方法1：手动下载

```bash
# 1. 进入相应目录
cd /Users/julian/movie-ticket-system-full/backend/src/main/resources/static/images/movies/now-showing

# 2. 下载海报（带正确的请求头）
curl -L -o "new-movie.jpg" \
  -H "User-Agent: Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36" \
  -H "Referer: https://movie.douban.com/" \
  "豆瓣海报URL"

# 3. 更新数据库
mysql -u root movie_ticket_system -e "UPDATE movie SET poster = '/images/movies/now-showing/new-movie.jpg' WHERE title = '电影名称';"
```

### 方法2：使用脚本

创建 `download-posters.sh` 脚本批量下载。

## 图片来源

目前所有海报均来自豆瓣电影（https://movie.douban.com）

下载时需要添加以下请求头绕过防盗链：
- `User-Agent: Mozilla/5.0 ...`
- `Referer: https://movie.douban.com/`

## 静态资源配置

Spring Boot 默认将 `src/main/resources/static/` 目录下的文件作为静态资源。

Spring Security 配置中已添加 `/images/**` 到白名单，允许公开访问。

## 图片规格

- **格式**: JPG
- **建议尺寸**: 400x600 (2:3 比例)
- **文件大小**: 约 10-20KB
- **质量**: 高清
