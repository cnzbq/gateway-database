package cn.zbq.gateway.route;

import cn.zbq.gateway.entity.RouteConfig;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NullMarked;
import org.springframework.cloud.gateway.filter.FilterDefinition;
import org.springframework.cloud.gateway.handler.predicate.PredicateDefinition;
import org.springframework.cloud.gateway.route.InMemoryRouteDefinitionRepository;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionRepository;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static java.util.Collections.synchronizedMap;

/**
 * 数据库路由定义存储库
 *
 * @author zbq
 * @see InMemoryRouteDefinitionRepository
 * @since 2025/12/21
 */
@NullMarked
@Slf4j
@Component
public class DatabaseRouteDefinitionRepository implements RouteDefinitionRepository {

    private final Map<String, RouteDefinition> routes = synchronizedMap(new LinkedHashMap<>());

    private final ObjectMapper objectMapper;

    public DatabaseRouteDefinitionRepository(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Flux<RouteDefinition> getRouteDefinitions() {
        Map<String, RouteDefinition> routesSafeCopy = new LinkedHashMap<>(routes);
        return Flux.fromIterable(routesSafeCopy.values());
    }

    @Override
    public Mono<Void> save(Mono<RouteDefinition> route) {
        return route.flatMap(r -> {
            if (ObjectUtils.isEmpty(r.getId())) {
                return Mono.error(new IllegalArgumentException("id may not be empty"));
            }
            routes.put(r.getId(), r);
            return Mono.empty();
        });
    }

    @Override
    public Mono<Void> delete(Mono<String> routeId) {
        return routeId.flatMap(id -> {
            if (routes.containsKey(id)) {
                routes.remove(id);
                return Mono.empty();
            }
            return Mono.defer(() -> Mono.error(new NotFoundException("RouteDefinition not found: " + routeId)));
        });
    }

    @SuppressWarnings("unchecked")
    public void updateRoutes(List<RouteConfig> dbRoutes) {
        routes.clear();

        dbRoutes.forEach(dbRoute -> {
            RouteDefinition routeDefinition = new RouteDefinition();
            routeDefinition.setId(dbRoute.getRouteId());
            routeDefinition.setUri(URI.create(dbRoute.getUri()));
            routeDefinition.setOrder(dbRoute.getOrders() != null ? dbRoute.getOrders() : 0);

            try {
                if (StringUtils.hasText(dbRoute.getPredicates())) {
                    List<Map<String, Object>> predicates = objectMapper.readValue(
                            dbRoute.getPredicates(),
                            new TypeReference<>() {
                            }
                    );

                    // 处理断言谓词
                    predicates.forEach(predicate -> {
                        PredicateDefinition pd = new PredicateDefinition();
                        pd.setName(predicate.get("name").toString());
                        pd.setArgs((Map<String, String>) predicate.get("args"));
                        routeDefinition.getPredicates().add(pd);
                    });
                }

                if (StringUtils.hasText(dbRoute.getFilters())) {
                    List<Map<String, Object>> filters = objectMapper.readValue(
                            dbRoute.getFilters(),
                            new TypeReference<>() {
                            }
                    );

                    // 处理过滤谓词
                    filters.forEach(filter -> {
                        FilterDefinition fd = new FilterDefinition();
                        fd.setName(filter.get("name").toString());
                        fd.setArgs((Map<String, String>) filter.get("args"));
                        routeDefinition.getFilters().add(fd);
                    });
                }

                routes.put(dbRoute.getRouteId(), routeDefinition);
            } catch (Exception e) {
                log.error("Error processing route for routeId: {}", dbRoute.getRouteId(), e);
            }
        });
    }
}
