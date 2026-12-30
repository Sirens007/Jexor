# 账号密码
# 表名小写 多个单词用下划线隔开 全部以tb开头

create table tb_sys_user (
    # 此处不设自增()
    user_id bigint unsigned not null comment '用户id(主键)',
    user_account varchar(20) not null comment '账号',
    nick_name varchar(20) comment '昵称',
    password varchar(60) comment '密码',

    create_by bigint unsigned not null comment '创建人',
    create_time datetime not null comment '创建时间',
    update_by bigint unsigned comment '更新人',
    update_time datetime comment '更新时间',

    primary key (`user_id`),
    unique key `idx_user_account` (`user_account`)
);


-- 题库管理
-- B端：列表功能、添加题目、编辑、删除
-- C端：题库列表功能、题目热榜列表、答题、竞赛开始答题、竞赛练习
create table tb_question(
    question_id bigint unsigned not null  comment '题目id',
    title varchar(50) not null comment '题目标题',
    difficulty tinyint not null comment '题目难度 1:简单 2:中等 3:困难',

    -- 时间(ms) 空间(B)
    time_limit int unsigned not null comment '时间限制（毫秒）',
    space_limit int unsigned not null comment '空间限制（字节）',
    content varchar(1000) not null comment '题目内容（Markdown）',
    question_case varchar(1000) comment '判题用例',
    default_code varchar(500) not null comment '提交编辑器中的初始代码',
    main_fuc varchar(500) comment '判题入口代码',

    create_by bigint unsigned not null comment '创建人',
    create_time datetime not null comment '创建时间',
    update_by bigint unsigned comment '更新人',
    update_time datetime comment '更新时间',

    primary key (`question_id`)
);


