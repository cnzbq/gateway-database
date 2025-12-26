CREATE TABLE IF NOT EXISTS `route_config`
(
    `id`          bigint(20)   NOT NULL AUTO_INCREMENT,
    `route_id`    varchar(100) NOT NULL COMMENT '路由ID',
    `uri`         varchar(500) NOT NULL COMMENT '转发目标URI',
    `predicates`  text         DEFAULT NULL COMMENT '断言配置(JSON格式)',
    `filters`     text         DEFAULT NULL COMMENT '过滤器配置(JSON格式)',
    `orders`      int(11)      DEFAULT 0 COMMENT '排序',
    `description` varchar(255) DEFAULT NULL COMMENT '描述',
    `status`      tinyint(4)   DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    `created_at`  datetime     DEFAULT NULL COMMENT '创建时间',
    `updated_at`  datetime     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_route_id` (`route_id`)
) ENGINE = InnoDB;