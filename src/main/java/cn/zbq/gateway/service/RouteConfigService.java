package cn.zbq.gateway.service;

import cn.zbq.gateway.entity.RouteConfig;
import cn.zbq.gateway.mapper.RouteConfigMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 路由配置服务
 *
 * @author zbq
 * @since 2025/12/21
 */
@Slf4j
@Service
public class RouteConfigService extends ServiceImpl<RouteConfigMapper, RouteConfig> {

    /**
     * 获取所有激活的路由
     *
     * @return 所有激活的路由
     */
    public List<RouteConfig> getActiveRoutes() {
        return this.baseMapper.selectList(Wrappers.<RouteConfig>lambdaQuery().eq(RouteConfig::getStatus, 1));
    }

}
