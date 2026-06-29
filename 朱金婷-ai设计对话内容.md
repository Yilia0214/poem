# 朱金婷 - AI设计对话内容

---

## 对话1：架构优化建议

**用户**：我负责的部分是（全局搜索与分类筛选）
负责页面：网站首页（包括下面所有列表）、诗词分类/标签页、诗词搜索结果页。你作为软件架构师，对我负责的部分提出优化建议

**AI**：已全面阅读代码库，以下是架构优化建议报告。

### 当前架构总览

| 页面 | 前端文件 | 后端接口 |
|------|---------|---------|
| 首页 | `home/Index.vue` | `/poetry/hot`, `/poetry/random`, `/author/famous`, `/dynasty/list` |
| 诗词列表页 | `poetry/List.vue` | `/poetry/list?dynastyId=&categoryId=&keyword=` |
| 搜索结果页 | `search/Result.vue` | `/poetry/search?keyword=` |
| 分类页 | `category/List.vue` | `/category/tree` |

### 关键问题与优化方案

#### 🔴 问题1：N+1 标签查询（性能瓶颈最严重）

**现状**：在 `PoetryServiceImpl.getPoetryPage()` 中，每页返回 N 条记录，每条记录单独调用一次 `tagService.getTagsByPoetryId()`，产生 N+1 次数据库查询。

```java
result.getRecords().forEach(vo -> vo.setTags(tagService.getTagsByPoetryId(vo.getId())));
//                                    ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^ N+1!
```

**建议**：改用一次批量查询，通过 `poetry_ids IN (...)` 一次性查出所有标签。

---

#### 🔴 问题2：`ORDER BY RAND()` 性能灾难

**现状**：首页"随机推荐"用 `ORDER BY RAND() LIMIT N`，对全表生成随机数再排序，数据量上万后性能急剧下降。

**建议**：改用 `SELECT * FROM poem_poetry WHERE id >= FLOOR(RAND() * max_id) LIMIT N`，或增加缓存层。

---

#### 🔴 问题3：`LIKE '%keyword%'` 搜索不可用索引

**现状**：搜索接口使用 `LIKE '%keyword%'` 前后模糊匹配，MySQL 无法使用索引。

**建议**：
- **短期**：至少对 `title` 和 `author.name` 使用 `LIKE 'keyword%'`（前匹配可走索引）
- **中期**：引入 MySQL 全文索引（`FULLTEXT INDEX`）+ `MATCH AGAINST`

---

#### 🔴 问题4：首页无缓存策略

**现状**：每次刷新首页全部重新查询数据库。

**建议**：
- 朝代列表加本地缓存（Caffeine，30分钟过期）
- 热门诗词加短时缓存（5分钟）

---

#### 🔴 问题5：搜索结果页缺乏高级组合筛选

**现状**：搜索结果页只有单一关键词搜索。

**建议**：增加二级筛选面板，支持关键词 + 朝代 + 分类的组合查询，以及按时间/热度/点赞排序。

---

#### 🔴 问题6：分类/标签缺少独立详情页

**现状**：分类页只展示分类树，没有标签浏览页和标签筛选功能。

**建议**：在 `poetry/List.vue` 筛选栏中增加标签筛选入口。

---

#### 🔴 问题7：筛选状态未能深度绑定 URL

**现状**：筛选变更后 URL 未同步更新。

**建议**：用 `watch` 将 `filters` 变化同步到 `route.query`。

---

#### 🔴 问题8：搜索没有防抖和自动补全

**建议**：
- 搜索框加入 debounce（300ms）
- 增加搜索建议弹出层
- 后端新增 `/poetry/suggest?keyword=` 轻量接口

### 改动优先级排序

| 优先级 | 问题 | 影响面 | 收益 |
|--------|------|--------|------|
| P0 | N+1 标签查询 | 每个列表页 | 减少 N 次 DB 查询 |
| P0 | ORDER BY RAND() | 首页 | 大数据量下性能提升 100x+ |
| P1 | LIKE 搜索优化 | 搜索 | 搜索响应速度 |
| P1 | 搜索结果+组合筛选 | 搜索页 | 功能完整性 |
| P2 | 首页缓存策略 | 首页 | 减少不必要 DB 查询 |
| P2 | 筛选状态+URL同步 | 列表页 | 用户体验 |
| P3 | 搜索自动补全 | 搜索 | 用户体验 |
| P3 | 标签筛选支持 | 列表页 | 功能完整性 |

---

## 对话2：数据库表优化建议

**用户**：对于这些表有什么优化意见吗

**AI**：已全面审查数据库表结构，以下是优化建议。

### 一、直接相关的表

#### 1. `poem_poetry` — 核心表

**建议**：

① 添加全文索引（搜索接口从 `LIKE` 改为 `MATCH AGAINST`）
```sql
ALTER TABLE `poem_poetry` ADD FULLTEXT INDEX `ft_content` (`title`, `content`);
```

② 添加复合索引（覆盖最常见的筛选组合）
```sql
ALTER TABLE `poem_poetry` ADD INDEX `idx_dynasty_category` (`dynasty_id`, `category_id`);
ALTER TABLE `poem_poetry` ADD INDEX `idx_status_view` (`status`, `view_count` DESC);
```

③ 计数热点问题：`view_count/like_count/collect_count` 高并发下是行锁热点，建议引入 Redis 计数缓冲。

---

#### 2. `poem_poetry_tag` — 标签关联表

**当前问题**：没有任何独立索引，只有主键索引。

**建议**：
```sql
ALTER TABLE `poem_poetry_tag` ADD INDEX `idx_poetry_id` (`poetry_id`);
ALTER TABLE `poem_poetry_tag` ADD INDEX `idx_tag_id` (`tag_id`);
ALTER TABLE `poem_poetry_tag` ADD UNIQUE INDEX `uk_poetry_tag` (`poetry_id`, `tag_id`);
```

**收益**：解决 N+1 标签查询问题。

---

#### 3. `poem_tag`

当前 `UNIQUE INDEX idx_name(name)` 合理，无问题。可按需加 `idx_use_count` 支持标签云。

#### 4. `poem_category`

当前 `INDEX idx_parent(parent_id)` 合理，支持树形递归查询，无问题。

---

### 二、全部表通用优化

#### 5. 缺失的时间戳索引

```sql
ALTER TABLE `poem_poetry` ADD INDEX `idx_create_time` (`create_time` DESC);
ALTER TABLE `poem_comment` ADD INDEX `idx_create_time` (`create_time` DESC);
```

#### 6. 冗余计数的数据一致性

`poem_tag.use_count` 和 `poem_author.poem_count` 是冗余计数，建议加定时任务校正：
```sql
UPDATE poem_tag t SET t.use_count = (
  SELECT COUNT(*) FROM poem_poetry_tag pt WHERE pt.tag_id = t.id
);
```

### 总结：改动优先级

| 优先级 | 表 | 改动 | 影响功能 |
|--------|-----|------|---------|
| **P0** | `poem_poetry` | 加 `FULLTEXT INDEX` | 搜索速度 |
| **P0** | `poem_poetry_tag` | 加 `idx_poetry_id` 和 `uk_poetry_tag` | 消除 N+1、标签筛选 |
| **P1** | `poem_poetry` | 加 `idx_dynasty_category` 和 `idx_status_view` | 筛选页性能、首页热门榜 |
| **P1** | `poem_poetry` | 加 `idx_create_time` | 列表分页排序 |
| **P2** | `poem_tag` | 加 `idx_use_count` | 标签云/热门标签 |
| **P2** | 冗余计数字段 | 定时校正任务 | 数据一致性 |

---

*对话日期：2026-06-29*
*项目：古诗词学习网站（final_poem_five）*