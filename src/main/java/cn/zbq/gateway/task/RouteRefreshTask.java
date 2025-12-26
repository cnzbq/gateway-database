package cn.zbq.gateway.task;

import cn.zbq.gateway.entity.RouteConfig;
import cn.zbq.gateway.route.DatabaseRouteDefinitionRepository;
import cn.zbq.gateway.service.RouteConfigService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.event.RefreshRoutesEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 路由刷新任务
 *
 * @author zbq
 * @since 2025/12/21
 */
@Slf4j
@Component
public class RouteRefreshTask {
    private final RouteConfigService routeConfigService;

    private final DatabaseRouteDefinitionRepository dynamicRouteService;

    private final ApplicationEventPublisher publisher;

    public RouteRefreshTask(RouteConfigService routeConfigService, DatabaseRouteDefinitionRepository dynamicRouteService,
                            ApplicationEventPublisher publisher) {
        this.routeConfigService = routeConfigService;
        this.dynamicRouteService = dynamicRouteService;
        this.publisher = publisher;
    }

    @PostConstruct
    public void initRoutes() {
        refreshRoutes();
    }

    @Scheduled(fixedDelayString = "${gateway.route.refresh.interval:5000}")
    public void refreshRoutes() {
        try {
            log.info("开始刷新路由配置...");
            List<RouteConfig> routes = routeConfigService.getActiveRoutes();
            dynamicRouteService.updateRoutes(routes);
            publisher.publishEvent(new RefreshRoutesEvent(this));
            log.info("路由配置刷新完成，共加载 {} 条路由", routes.size());
        } catch (Exception e) {
            log.error("路由刷新失败", e);
        }
    }
}
