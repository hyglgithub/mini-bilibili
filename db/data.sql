-- ============================================================
-- mini-bilibili 种子数据（PostgreSQL / Supabase，可重复执行）
-- 默认账号：用户名 admin / 密码 123456（BCrypt）
-- 供最小前端与接口冒烟验证使用
-- ============================================================

-- 1. 系统用户（登录走 auth_user，密码 BCrypt(123456)）
INSERT INTO auth_user (id, user_name, nick_name, password, status, email, phone_number, sex, avatar, user_type, del_flag, create_time)
VALUES (1, 'admin', '管理员', '$2b$10$gGIcQ.H6Yke/t9qrXnxpeeM1nQLx/G02U2fu4VU10Gm9oNG65i58S', '0', 'admin@bili.local', '13800000000', '0', '', '0', 0, NOW())
ON CONFLICT (id) DO NOTHING;
SELECT setval(pg_get_serial_sequence('auth_user','id'), 1, true);

-- 2. 角色 + 菜单 + 关联（selectPermsByUserId 需要）
INSERT INTO auth_role (id, name, role_key, status, del_flag) VALUES (1, '管理员', 'admin', '0', 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO auth_menu (id, menu_name, path, component, visible, status, perms, icon, del_flag)
VALUES (1, '视频管理', 'video', NULL, '0', '0', 'video:list', '', 0)
ON CONFLICT (id) DO NOTHING;
INSERT INTO auth_user_role (user_id, role_id) VALUES (1, 1) ON CONFLICT DO NOTHING;
INSERT INTO auth_role_menu (role_id, menu_id) VALUES (1, 1) ON CONFLICT DO NOTHING;

-- 4. 视频字典
INSERT INTO video_type (id, name, create_time) VALUES (1, '科技', NOW()), (2, '生活', NOW()), (3, '动画', NOW())
ON CONFLICT (id) DO NOTHING;
INSERT INTO video_status (id, name, create_time) VALUES (1, '正常', NOW())
ON CONFLICT (id) DO NOTHING;
INSERT INTO video_section (id, name, sort, create_time) VALUES (1, '推荐', 1, NOW())
ON CONFLICT (id) DO NOTHING;
INSERT INTO video_tag (id, name, create_time) VALUES (1, 'Java', NOW()), (2, 'Spring', NOW()), (3, '前端', NOW())
ON CONFLICT (id) DO NOTHING;

-- 5. 示例视频（Video 实体 -> video 表，≥10 条）
INSERT INTO video (id, cover_image, title, type, section_id, description, duration, view_count, status_id, video_path, user_id, likes, coins, collections, shares, create_time, update_time)
VALUES
    (1, '/media/covers/cover-1.svg', 'Spring Boot 快速入门', 1, 1, '从零搭建一个 Spring Boot 项目', 600, 1024, 1, '/media/flower.mp4', 1, '10', '5', '3', '2', NOW(), NOW()),
    (2, '/media/covers/cover-2.svg', 'PostgreSQL 迁移实践', 1, 1, '关系型数据库到 PostgreSQL 的迁移记录', 900, 512, 1, '/media/sintel.mp4', 1, '8', '2', '1', '1', NOW(), NOW()),
    (3, '/media/covers/cover-3.svg', '前端三件套复习', 3, 1, 'HTML CSS JavaScript 基础回顾', 300, 256, 1, '/media/flower.mp4', 1, '5', '1', '0', '0', NOW(), NOW()),
    (4, '/media/covers/cover-4.svg', 'Redis 缓存设计实战', 1, 1, '缓存穿透、击穿、雪崩解决方案', 720, 880, 1, '/media/sintel.mp4', 1, '12', '6', '4', '3', NOW(), NOW()),
    (5, '/media/covers/cover-5.svg', 'RabbitMQ 消息推送', 1, 1, '关注系统与推模式实现', 810, 640, 1, '/media/flower.mp4', 1, '9', '4', '2', '1', NOW(), NOW()),
    (6, '/media/covers/cover-6.svg', 'MinIO 对象存储入门', 2, 1, '预签名 URL 与分片上传', 540, 430, 1, '/media/sintel.mp4', 1, '7', '3', '2', '1', NOW(), NOW()),
    (7, '/media/covers/cover-7.svg', 'RoaringBitmap 原理', 1, 1, '用户行为数据压缩实践', 660, 320, 1, '/media/flower.mp4', 1, '6', '2', '1', '0', NOW(), NOW()),
    (8, '/media/covers/cover-8.svg', 'Spring Security 配置', 1, 1, 'JWT 认证与 profile 拆分', 780, 510, 1, '/media/sintel.mp4', 1, '8', '3', '2', '1', NOW(), NOW()),
    (9, '/media/covers/cover-9.svg', '视频热度排行算法', 1, 1, '时间衰减与小根堆', 600, 290, 1, '/media/flower.mp4', 1, '5', '2', '1', '0', NOW(), NOW()),
    (10, '/media/covers/cover-10.svg', '个性化推荐系统', 1, 1, '标签概率与随机因子', 900, 380, 1, '/media/sintel.mp4', 1, '7', '3', '2', '1', NOW(), NOW())
ON CONFLICT (id) DO NOTHING;
SELECT setval(pg_get_serial_sequence('video','id'), 10, true);
SELECT setval(pg_get_serial_sequence('video_type','id'), 3, true);
SELECT setval(pg_get_serial_sequence('video_status','id'), 1, true);
SELECT setval(pg_get_serial_sequence('video_section','id'), 1, true);
SELECT setval(pg_get_serial_sequence('video_tag','id'), 3, true);

-- 6. 视频标签映射
INSERT INTO video_tag_map (id, video_id, tag_id) VALUES (1, 1, 1), (2, 1, 2), (3, 2, 1)
ON CONFLICT (id) DO NOTHING;

-- 7. 示例评论（≥20 条，满足 spec §5.3 种子数据要求）
INSERT INTO video_comment (id, video_id, user_id, parent_id, reply_user_id, reply_comment_id, content, likes, images, create_time, del_flag) VALUES
    (1, 1, 1, 0, 0, 0, '讲得很清楚，受益了！', 5, '', NOW(), 0),
    (2, 1, 1, 0, 0, 0, '期待下一期', 4, '', NOW(), 0),
    (3, 1, 1, 0, 0, 0, '干货满满', 3, '', NOW(), 0),
    (4, 1, 1, 0, 0, 0, '收藏了慢慢看', 2, '', NOW(), 0),
    (5, 1, 1, 0, 0, 0, '讲得不错', 2, '', NOW(), 0),
    (6, 1, 1, 0, 0, 0, '学习了', 1, '', NOW(), 0),
    (7, 2, 1, 0, 0, 0, '迁移踩坑总结很实用', 6, '', NOW(), 0),
    (8, 2, 1, 0, 0, 0, '正好需要，感谢', 5, '', NOW(), 0),
    (9, 2, 1, 0, 0, 0, 'pooler 那段讲得很好', 4, '', NOW(), 0),
    (10, 2, 1, 0, 0, 0, '已按步骤操作成功', 3, '', NOW(), 0),
    (11, 2, 1, 0, 0, 0, '问一下驱动版本', 2, '', NOW(), 0),
    (12, 2, 1, 0, 0, 0, '支持一下', 1, '', NOW(), 0),
    (13, 3, 1, 0, 0, 0, '前端基础回顾好评', 4, '', NOW(), 0),
    (14, 3, 1, 0, 0, 0, '讲得很细致', 3, '', NOW(), 0),
    (15, 3, 1, 0, 0, 0, '适合新手', 2, '', NOW(), 0),
    (16, 3, 1, 0, 0, 0, '很适合查漏补缺', 2, '', NOW(), 0),
    (17, 4, 1, 0, 0, 0, '不错', 2, '', NOW(), 0),
    (18, 5, 1, 0, 0, 0, '好评', 1, '', NOW(), 0),
    (19, 6, 1, 0, 0, 0, '继续加油', 1, '', NOW(), 0),
    (20, 7, 1, 0, 0, 0, '已三连', 1, '', NOW(), 0),
    (21, 8, 1, 0, 0, 0, '很实用', 1, '', NOW(), 0),
    (22, 9, 1, 0, 0, 0, '顶', 1, '', NOW(), 0)
ON CONFLICT (id) DO NOTHING;
SELECT setval(pg_get_serial_sequence('video_comment','id'), 22, true);

INSERT INTO video_collection (id, user_id, name, is_public, created_time, updated_time)
VALUES (1, 1, '默认收藏夹', false, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;
SELECT setval(pg_get_serial_sequence('video_collection','id'), 1, true);

-- 显式主键种子导入后同步 identity 序列，避免后续新增记录主键冲突
SELECT setval(pg_get_serial_sequence('auth_user','id'), COALESCE((SELECT MAX(id) FROM auth_user), 1), true);
SELECT setval(pg_get_serial_sequence('auth_role','id'), COALESCE((SELECT MAX(id) FROM auth_role), 1), true);
SELECT setval(pg_get_serial_sequence('auth_menu','id'), COALESCE((SELECT MAX(id) FROM auth_menu), 1), true);
SELECT setval(pg_get_serial_sequence('video','id'), COALESCE((SELECT MAX(id) FROM video), 1), true);
SELECT setval(pg_get_serial_sequence('video_section','id'), COALESCE((SELECT MAX(id) FROM video_section), 1), true);
SELECT setval(pg_get_serial_sequence('video_type','id'), COALESCE((SELECT MAX(id) FROM video_type), 1), true);
SELECT setval(pg_get_serial_sequence('video_status','id'), COALESCE((SELECT MAX(id) FROM video_status), 1), true);
SELECT setval(pg_get_serial_sequence('video_tag','id'), COALESCE((SELECT MAX(id) FROM video_tag), 1), true);
SELECT setval(pg_get_serial_sequence('video_tag_map','id'), COALESCE((SELECT MAX(id) FROM video_tag_map), 1), true);
