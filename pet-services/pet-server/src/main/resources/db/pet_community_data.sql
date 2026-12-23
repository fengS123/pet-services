-- 萌宠之家：社区/秒杀/附近店铺/签到/UV 相关扩展表（表结构和 hm-dianping 保持一致，数据换成宠物主题）
USE sky_take_out;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS=0;
DROP TABLE IF EXISTS `tb_blog_comments`;
DROP TABLE IF EXISTS `tb_blog`;
DROP TABLE IF EXISTS `tb_follow`;
DROP TABLE IF EXISTS `tb_seckill_voucher`;
DROP TABLE IF EXISTS `tb_voucher_order`;
DROP TABLE IF EXISTS `tb_voucher`;
DROP TABLE IF EXISTS `tb_shop`;
DROP TABLE IF EXISTS `tb_shop_type`;
DROP TABLE IF EXISTS `tb_user_info`;
DROP TABLE IF EXISTS `tb_user`;
CREATE TABLE `tb_user` (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `phone` varchar(11) NOT NULL COMMENT '手机号码',
  `password` varchar(128) DEFAULT '' COMMENT '密码，加密存储',
  `nick_name` varchar(32) DEFAULT '' COMMENT '昵称',
  `icon` varchar(255) DEFAULT '' COMMENT '人物头像',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniqe_key_phone` (`phone`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COMMENT='萌宠之家短信登录用户';

CREATE TABLE `tb_user_info` (
  `user_id` bigint UNSIGNED NOT NULL COMMENT '主键，用户id',
  `city` varchar(64) DEFAULT '' COMMENT '城市名称',
  `introduce` varchar(128) DEFAULT NULL COMMENT '个人介绍',
  `fans` int UNSIGNED DEFAULT 0 COMMENT '粉丝数量',
  `followee` int UNSIGNED DEFAULT 0 COMMENT '关注数量',
  `gender` tinyint(1) UNSIGNED DEFAULT 0 COMMENT '性别',
  `birthday` date DEFAULT NULL COMMENT '生日',
  `credits` int UNSIGNED DEFAULT 0 COMMENT '积分',
  `level` tinyint(1) UNSIGNED DEFAULT 0 COMMENT '会员级别',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户详情';

CREATE TABLE `tb_shop_type` (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(32) DEFAULT NULL COMMENT '类型名称',
  `icon` varchar(255) DEFAULT NULL COMMENT '图标',
  `sort` int UNSIGNED DEFAULT NULL COMMENT '顺序',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COMMENT='萌宠之家门店类型';

CREATE TABLE `tb_shop` (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(128) NOT NULL COMMENT '商铺名称',
  `type_id` bigint UNSIGNED NOT NULL COMMENT '商铺类型id',
  `images` varchar(1024) NOT NULL COMMENT '商铺图片，多个图片以逗号隔开',
  `area` varchar(128) DEFAULT NULL COMMENT '商圈',
  `address` varchar(255) NOT NULL COMMENT '地址',
  `x` double UNSIGNED NOT NULL COMMENT '经度',
  `y` double UNSIGNED NOT NULL COMMENT '纬度',
  `avg_price` bigint UNSIGNED DEFAULT NULL COMMENT '均价',
  `sold` int UNSIGNED NOT NULL COMMENT '销量',
  `comments` int UNSIGNED NOT NULL COMMENT '评论数量',
  `score` int UNSIGNED NOT NULL COMMENT '评分（分乘10）',
  `open_hours` varchar(32) DEFAULT NULL COMMENT '营业时间',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `foreign_key_type` (`type_id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COMMENT='萌宠之家附近门店';

CREATE TABLE `tb_voucher` (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `shop_id` bigint UNSIGNED DEFAULT NULL COMMENT '商铺id',
  `title` varchar(255) NOT NULL COMMENT '代金券标题',
  `sub_title` varchar(255) DEFAULT NULL COMMENT '副标题',
  `rules` varchar(1024) DEFAULT NULL COMMENT '使用规则',
  `pay_value` bigint UNSIGNED NOT NULL COMMENT '支付金额（分）',
  `actual_value` bigint NOT NULL COMMENT '抵扣金额（分）',
  `type` tinyint(1) UNSIGNED NOT NULL DEFAULT 0 COMMENT '0普通券；1秒杀券',
  `status` tinyint(1) UNSIGNED NOT NULL DEFAULT 1 COMMENT '1上架；2下架；3过期',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COMMENT='萌宠之家优惠券';

CREATE TABLE `tb_seckill_voucher` (
  `voucher_id` bigint UNSIGNED NOT NULL COMMENT '关联优惠券id',
  `stock` int NOT NULL COMMENT '库存',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `begin_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '生效时间',
  `end_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '失效时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`voucher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀优惠券';

CREATE TABLE `tb_voucher_order` (
  `id` bigint NOT NULL COMMENT '主键',
  `user_id` bigint UNSIGNED NOT NULL COMMENT '下单用户id',
  `voucher_id` bigint UNSIGNED NOT NULL COMMENT '优惠券id',
  `pay_type` tinyint(1) UNSIGNED NOT NULL DEFAULT 1 COMMENT '支付方式',
  `status` tinyint(1) UNSIGNED NOT NULL DEFAULT 1 COMMENT '订单状态',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
  `pay_time` timestamp NULL DEFAULT NULL COMMENT '支付时间',
  `use_time` timestamp NULL DEFAULT NULL COMMENT '核销时间',
  `refund_time` timestamp NULL DEFAULT NULL COMMENT '退款时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_voucher` (`user_id`,`voucher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀优惠券订单';

CREATE TABLE `tb_blog` (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `shop_id` bigint NOT NULL COMMENT '商户id',
  `user_id` bigint UNSIGNED NOT NULL COMMENT '用户id',
  `title` varchar(255) NOT NULL COMMENT '标题',
  `images` varchar(2048) NOT NULL COMMENT '探店照片，多张以逗号隔开',
  `content` varchar(2048) NOT NULL COMMENT '探店内容',
  `liked` int UNSIGNED NULL DEFAULT 0 COMMENT '点赞数量',
  `comments` int UNSIGNED NULL DEFAULT NULL COMMENT '评论数量',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COMMENT='达人探店笔记';

CREATE TABLE `tb_blog_comments` (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint UNSIGNED NOT NULL COMMENT '用户id',
  `blog_id` bigint UNSIGNED NOT NULL COMMENT '探店id',
  `parent_id` bigint UNSIGNED NOT NULL COMMENT '关联的1级评论id，一级评论为0',
  `answer_id` bigint UNSIGNED NOT NULL COMMENT '回复的评论id',
  `content` varchar(255) NOT NULL COMMENT '回复的内容',
  `liked` int UNSIGNED NULL DEFAULT NULL COMMENT '点赞数',
  `status` tinyint(1) UNSIGNED NULL DEFAULT 0 COMMENT '状态，0正常，1被举报，2禁止查看',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='探店评论';

CREATE TABLE `tb_follow` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint UNSIGNED NOT NULL COMMENT '用户id',
  `follow_user_id` bigint UNSIGNED NOT NULL COMMENT '关联的用户id',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='关注关系';

-- 门店类型
INSERT INTO tb_shop_type (id,name,icon,sort) VALUES (1,'宠物理发','http://localhost:8080/uploads/avatar/pet/pet-65.png',1);
INSERT INTO tb_shop_type (id,name,icon,sort) VALUES (2,'宠物洗澡','http://localhost:8080/uploads/avatar/pet/pet-62.png',2);
INSERT INTO tb_shop_type (id,name,icon,sort) VALUES (3,'宠物美容','http://localhost:8080/uploads/avatar/pet/pet-58.png',3);
INSERT INTO tb_shop_type (id,name,icon,sort) VALUES (4,'宠物寄养','http://localhost:8080/uploads/avatar/pet/pet-51.png',4);
INSERT INTO tb_shop_type (id,name,icon,sort) VALUES (5,'宠物医院','http://localhost:8080/uploads/avatar/pet/pet-54.png',5);
INSERT INTO tb_shop_type (id,name,icon,sort) VALUES (6,'宠物训练','http://localhost:8080/uploads/avatar/pet/pet-47.png',6);
INSERT INTO tb_shop_type (id,name,icon,sort) VALUES (7,'狗粮用品','http://localhost:8080/uploads/avatar/pet/pet-49.png',7);
INSERT INTO tb_shop_type (id,name,icon,sort) VALUES (8,'宠物零食','http://localhost:8080/uploads/avatar/pet/pet-46.png',8);
INSERT INTO tb_shop_type (id,name,icon,sort) VALUES (9,'宠物摄影','http://localhost:8080/uploads/avatar/pet/pet-52.png',9);
INSERT INTO tb_shop_type (id,name,icon,sort) VALUES (10,'宠物乐园','http://localhost:8080/uploads/avatar/pet/pet-69.png',10);

-- 附近宠物门店（北京西单/金融街附近坐标）
INSERT INTO tb_shop (id,name,type_id,images,area,address,x,y,avg_price,sold,comments,score,open_hours) VALUES (1,'萌宠造型馆(西单店)',1,'http://localhost:8080/uploads/avatar/pet/pet-65.png,http://localhost:8080/uploads/avatar/pet/service-package-37.png','西单','西城区西单北大街88号',116.3974,39.9087,88,326,128,48,'09:00-21:00');
INSERT INTO tb_shop (id,name,type_id,images,area,address,x,y,avg_price,sold,comments,score,open_hours) VALUES (2,'爪爪上门洗护中心',2,'http://localhost:8080/uploads/avatar/pet/pet-62.png,http://localhost:8080/uploads/avatar/pet/service-package-40.png','西单','西城区西单北大街120号',116.4012,39.9102,108,286,96,47,'08:00-22:00');
INSERT INTO tb_shop (id,name,type_id,images,area,address,x,y,avg_price,sold,comments,score,open_hours) VALUES (3,'毛孩子美容SPA馆',3,'http://localhost:8080/uploads/avatar/pet/pet-58.png,http://localhost:8080/uploads/avatar/pet/pet-61.png','金融街','西城区金融大街66号',116.391,39.906,168,194,75,49,'10:00-21:00');
INSERT INTO tb_shop (id,name,type_id,images,area,address,x,y,avg_price,sold,comments,score,open_hours) VALUES (4,'小熊宠物寄养酒店',4,'http://localhost:8080/uploads/avatar/pet/pet-51.png,http://localhost:8080/uploads/avatar/pet/pet-53.png','复兴门','西城区复兴门内大街28号',116.4055,39.913,80,210,68,46,'全天营业');
INSERT INTO tb_shop (id,name,type_id,images,area,address,x,y,avg_price,sold,comments,score,open_hours) VALUES (5,'萌爪宠物医院',5,'http://localhost:8080/uploads/avatar/pet/pet-54.png,http://localhost:8080/uploads/avatar/pet/pet-55.png','阜成门','西城区阜成门外大街18号',116.3898,39.9155,120,168,55,48,'00:00-24:00');
INSERT INTO tb_shop (id,name,type_id,images,area,address,x,y,avg_price,sold,comments,score,open_hours) VALUES (6,'快乐狗狗训练营',6,'http://localhost:8080/uploads/avatar/pet/pet-47.png,http://localhost:8080/uploads/avatar/pet/pet-50.png','复兴门','西城区月坛北街9号',116.409,39.9035,99,118,40,45,'09:00-20:00');
INSERT INTO tb_shop (id,name,type_id,images,area,address,x,y,avg_price,sold,comments,score,open_hours) VALUES (7,'汪汪粮仓(西单店)',7,'http://localhost:8080/uploads/avatar/pet/pet-49.png,http://localhost:8080/uploads/avatar/pet/pet-46.png','西单','西城区西单北大街56号',116.3945,39.911,85,520,186,49,'09:00-22:00');
INSERT INTO tb_shop (id,name,type_id,images,area,address,x,y,avg_price,sold,comments,score,open_hours) VALUES (8,'喵呜零食铺',8,'http://localhost:8080/uploads/avatar/pet/pet-46.png,http://localhost:8080/uploads/avatar/pet/pet-48.png','宣武门','西城区宣武门外大街77号',116.402,39.9068,20,233,59,47,'10:00-22:00');
INSERT INTO tb_shop (id,name,type_id,images,area,address,x,y,avg_price,sold,comments,score,open_hours) VALUES (9,'爪印宠物摄影',9,'http://localhost:8080/uploads/avatar/pet/pet-52.png,http://localhost:8080/uploads/avatar/pet/pet-67.png','金融街','西城区太平桥大街22号',116.3875,39.9095,199,82,26,48,'10:00-20:00');
INSERT INTO tb_shop (id,name,type_id,images,area,address,x,y,avg_price,sold,comments,score,open_hours) VALUES (10,'毛球宠物乐园',10,'http://localhost:8080/uploads/avatar/pet/pet-69.png,http://localhost:8080/uploads/avatar/pet/pet-51.png','王府井','东城区东单北大街99号',116.4125,39.9175,60,145,44,46,'09:00-19:00');
INSERT INTO tb_shop (id,name,type_id,images,area,address,x,y,avg_price,sold,comments,score,open_hours) VALUES (11,'爱宠生活馆(王府井店)',7,'http://localhost:8080/uploads/avatar/pet/pet-49.png,http://localhost:8080/uploads/avatar/pet/pet-69.png','王府井','东城区王府井大街200号',116.4105,39.914,65,198,62,48,'10:00-22:00');
INSERT INTO tb_shop (id,name,type_id,images,area,address,x,y,avg_price,sold,comments,score,open_hours) VALUES (12,'萌宠美容工作室(金融街店)',3,'http://localhost:8080/uploads/avatar/pet/pet-66.png,http://localhost:8080/uploads/avatar/pet/pet-58.png','金融街','西城区金融大街33号',116.3652,39.913,138,97,34,49,'09:30-20:30');

-- 短信登录演示用户（手机号 + Redis 验证码登录，新手机号自动注册）
INSERT INTO tb_user (id,phone,password,nick_name,icon) VALUES (1,'13686869696','','柯基麻麻','http://localhost:8080/uploads/avatar/pet/pet-65.png');
INSERT INTO tb_user (id,phone,password,nick_name,icon) VALUES (2,'13838411438','','猫奴小橘','http://localhost:8080/uploads/avatar/pet/pet-67.png');
INSERT INTO tb_user (id,phone,password,nick_name,icon) VALUES (3,'13456789011','','泰迪造型师','http://localhost:8080/uploads/avatar/pet/pet-66.png');
INSERT INTO tb_user (id,phone,password,nick_name,icon) VALUES (4,'13456789001','','汪星人食堂','http://localhost:8080/uploads/avatar/pet/pet-49.png');
INSERT INTO tb_user_info (user_id,city,introduce,fans,followee,gender,credits,level) VALUES (1,'北京','柯基麻麻，喜欢带毛孩子体验各种宠物服务',128,26,1,2680,3);
INSERT INTO tb_user_info (user_id,city,introduce,fans,followee,gender,credits,level) VALUES (2,'北京','一家三猫，资深猫奴，分享猫咪洗护和零食测评',96,18,1,1920,2);
INSERT INTO tb_user_info (user_id,city,introduce,fans,followee,gender,credits,level) VALUES (3,'北京','宠物美容师，记录每一只毛孩子的变美瞬间',210,12,1,3560,4);
INSERT INTO tb_user_info (user_id,city,introduce,fans,followee,gender,credits,level) VALUES (4,'北京','狗狗营养与零食研究者，科学喂养实践者',75,30,0,1460,2);

-- 关注关系（启动时同步到 Redis follows:{userId} set，用于共同关注）
INSERT INTO tb_follow (user_id,follow_user_id) VALUES (1,2);
INSERT INTO tb_follow (user_id,follow_user_id) VALUES (1,3);
INSERT INTO tb_follow (user_id,follow_user_id) VALUES (2,3);
INSERT INTO tb_follow (user_id,follow_user_id) VALUES (2,4);
INSERT INTO tb_follow (user_id,follow_user_id) VALUES (3,2);
INSERT INTO tb_follow (user_id,follow_user_id) VALUES (3,4);
INSERT INTO tb_follow (user_id,follow_user_id) VALUES (4,1);
INSERT INTO tb_follow (user_id,follow_user_id) VALUES (4,3);
INSERT INTO tb_follow (user_id,follow_user_id) VALUES (1,4);

-- 优惠券：1 张秒杀券 + 1 张普通券
INSERT INTO tb_voucher (id,shop_id,title,sub_title,rules,pay_value,actual_value,type,status) VALUES (1,1,'新客专享30元洗护券','萌宠之家新客福利','仅限宠物理发/美容项目使用\\n不与其他优惠同享\\n每人限购1张',1000,3000,1,1);
INSERT INTO tb_voucher (id,shop_id,title,sub_title,rules,pay_value,actual_value,type,status) VALUES (2,2,'上门洗澡50元代金券','上门洗护更省心','满100元可用\\n限上门洗澡项目使用\\n有效期7天',4500,5000,0,1);
INSERT INTO tb_seckill_voucher (voucher_id,stock,begin_time,end_time) VALUES (1,100,DATE_SUB(NOW(),INTERVAL 1 HOUR),DATE_ADD(NOW(),INTERVAL 7 DAY));

-- 萌宠之家达人探店笔记
INSERT INTO tb_blog (id,shop_id,user_id,title,images,content,liked,comments,create_time) VALUES (1,1,1,'带柯基去做宠物SPA，香喷喷回家啦｜萌宠之家探店','http://localhost:8080/uploads/avatar/pet/pet-58.png,http://localhost:8080/uploads/avatar/pet/pet-61.png','周末带我家柯基到萌宠造型馆做了一次全套洗护。店里环境很干净，美容师很有耐心，药浴SPA之后毛发蓬松又顺滑，脚底毛和指甲也修得整整齐齐。店里还有精致洗护套餐，推荐附近的铲屎官来体验！',18,2,DATE_SUB(NOW(),INTERVAL 2 DAY));
INSERT INTO tb_blog (id,shop_id,user_id,title,images,content,liked,comments,create_time) VALUES (2,2,2,'足不出户给猫主子洗澡｜上门洗护初体验','http://localhost:8080/uploads/avatar/pet/pet-62.png,http://localhost:8080/uploads/avatar/pet/service-package-40.png','第一次预约上门洗澡，工作人员自带工具准时上门，猫咪全程应激很小。基础清洁、吹干、梳毛一步到位，洗完还帮忙剪了指甲、清理耳道。家里有毛孩子的上班族真的可以试试，省心又专业！',25,4,DATE_SUB(NOW(),INTERVAL 1 DAY));
INSERT INTO tb_blog (id,shop_id,user_id,title,images,content,liked,comments,create_time) VALUES (3,3,3,'泰迪精剪造型分享｜圆脸小可爱上线','http://localhost:8080/uploads/avatar/pet/pet-67.png,http://localhost:8080/uploads/avatar/pet/pet-66.png','今天给泰迪换了新造型，修剪之后脸圆圆的特别可爱。美容师会先沟通喜欢的风格，精剪造型很细致，毛量修得圆润自然，洗完澡香喷喷的，回头率超高！',12,1,DATE_SUB(NOW(),INTERVAL 3 DAY));
INSERT INTO tb_blog (id,shop_id,user_id,title,images,content,liked,comments,create_time) VALUES (4,7,4,'回购三次的无谷狗粮｜挑食狗狗也爱吃','http://localhost:8080/uploads/avatar/pet/pet-49.png,http://localhost:8080/uploads/avatar/pet/pet-46.png','我家狗狗很挑食，换了鸡肉全价成犬粮之后每次都能吃光。颗粒大小适中，闻起来是淡淡的肉香，搭配鸡肉冻干零食更是光盘。已经回购三次，便便也很正常，推荐给挑食的狗狗家长。',9,0,DATE_SUB(NOW(),INTERVAL 4 DAY));
INSERT INTO tb_blog (id,shop_id,user_id,title,images,content,liked,comments,create_time) VALUES (5,10,1,'周末遛娃好去处｜毛球宠物乐园撒欢记','http://localhost:8080/uploads/avatar/pet/pet-69.png,http://localhost:8080/uploads/avatar/pet/pet-51.png','周末带狗狗去了宠物乐园，场地很大很干净，草坪上可以自由奔跑。工作人员很热情，还有宠物寄养区。狗狗玩了一下午回家睡得特别香，下次还会再来！',7,1,DATE_SUB(NOW(),INTERVAL 5 DAY));
INSERT INTO tb_blog (id,shop_id,user_id,title,images,content,liked,comments,create_time) VALUES (6,4,2,'第一次寄养猫咪｜独立猫舍很安心','http://localhost:8080/uploads/avatar/pet/pet-52.png,http://localhost:8080/uploads/avatar/pet/pet-53.png','出差几天把猫咪送到小熊宠物寄养酒店，独立猫舍干净无异味，工作人员每天都会发视频报平安。回来之后猫咪状态很好，没有应激，寄养体验满分！',11,0,DATE_SUB(NOW(),INTERVAL 6 DAY));

SET FOREIGN_KEY_CHECKS=1;
SELECT id,name,type_id,x,y FROM tb_shop ORDER BY id;
SELECT id,title,liked FROM tb_blog ORDER BY liked DESC;
