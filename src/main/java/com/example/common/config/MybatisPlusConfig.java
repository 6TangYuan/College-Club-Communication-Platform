package com.example.common.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 核心配置 —— 修仙风格命名"万法归宗阵"。
 * <p>
 * 注册 MybatisPlus 拦截器链，当前包含：
 * <ul>
 *     <li>{@link PaginationInnerInterceptor} —— 分页插件（自动拦截分页查询）</li>
 * </ul>
 * </p>
 *
 * @author 修仙社团 · 阵法院
 */
@Configuration
public class MybatisPlusConfig {

    /**
     * 万法归宗 —— MybatisPlus 拦截器。
     * <p>
     * 分页插件会根据数据库类型自动拼接对应的分页方言（MySQL → LIMIT）。
     * </p>
     *
     * @return MybatisPlusInterceptor 拦截器实例
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        /*
         * 分页拦截器：
         * - DbType.MYSQL：自动适配 MySQL LIMIT 分页方言
         * - overflow = true：页码超过总页数时自动回到首页（避免空页）
         * - maxLimit = 1000L：单页最大条数限制，防止一次拉全表
         */
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
        paginationInterceptor.setOverflow(true);
        paginationInterceptor.setMaxLimit(1000L);

        interceptor.addInnerInterceptor(paginationInterceptor);
        return interceptor;
    }
}
