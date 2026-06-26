package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 修仙社团 · 山门入口。
 * <p>
 * Spring Boot 主启动类。
 * </p>
 *
 * @author 修仙社团 · 掌门殿
 */
@SpringBootApplication
@EnableScheduling
public class CultivationClubApplication {

    public static void main(String[] args) {
        SpringApplication.run(CultivationClubApplication.class, args);
        System.out.println("""

                ╔═══════════════════════════════════╗
                ║     ✦ 修仙社团 · 山门已启 ✦      ║
                ║   大学社团 Web 系统 v1.0.0        ║
                ╚═══════════════════════════════════╝
                """);
    }
}
