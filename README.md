# 通过数据库配置实现动态路由

### 功能描述

1. 支持动态配置路由id、目标uri、断言、过滤器等路由信息
2. 支持动态添加、删除、修改路由配置
3. 支持路由配置的热更新，无需重启网关服务
4. 示例采用H2数据库存储路由配置
5. 技术栈：Spring Cloud Gateway、H2数据库、MyBatis-Plus

### 配置说明

1. 断言和过滤器的配置采用json格式

对于Path断言，配置示例如下：

```json
[
  {
    "name": "Path",
    "args": {
      "patterns": "/**"
    }
  }
]
```

等同于

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: xxxx
          uri: xxxxxx
          predicates:
            - Path=/**
```

json格式说明

- 固定格式

```json
[
  {
    "name": "xxxx",
    "args": {
    }
  }
]
```

- `org.springframework.cloud.gateway.handler.predicate.PathRoutePredicateFactory`对应Path
- 此时name为Path
- args为PathRoutePredicateFactory类中定义的参数Config
- 对于`Path`断言，args中配置的key是无所谓的，由
  `org.springframework.cloud.gateway.handler.predicate.PathRoutePredicateFactory.shortcutType`可知，所以在args中配置为
  `patterns`或者`pattern`，甚至`_genkey_0`都是可以的
- [官方文档](https://docs.spring.io/spring-cloud-gateway/docs/current/reference/html/#gateway-request-predicates-factories)
- [配置绑定原理](https://blog.csdn.net/hhhjjjj/article/details/136559459)

2. 断言所在的包

`org.springframework.cloud.gateway.handler.predicate`

3. 过滤器所在的包

`org.springframework.cloud.gateway.filter`

### 配置示例

```sql
INSERT INTO `route_config` (`id`, `route_id`, `uri`, `predicates`, `filters`, `orders`,
                            `description`, `status`, `created_at`, `updated_at`)
VALUES (1, '
12345', 'http://127.0.0.1:8080',
        '[{\"name\":\"Path\",\"args\":{\"pattern\":\"/**\"}},{\"name\":\"Header\",\"args\":{\"header\":\"channel\",\"regexp\":\"12345\"}}]',
        '[{\"name\":\"DedupeResponseHeader\",\"args\":{\"headers\":\"Access-Control-Allow-Credentials,Access-Control-Allow-Origin\"}}]',
        0, NULL, 1, '2025-12-26 05:45:00', '2025-12-26 05:45:00');
```
