package com.themountain.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;
import com.themountain.api.service.support.SearchableJpaRepository;

import java.util.TimeZone;

@SpringBootApplication
@EnableScheduling
// 모든 리포지토리가 일관된 기본 정렬(최신 등록순)과 목록 검색을 쓰도록 공통 기본 클래스를 지정한다.
@EnableJpaRepositories(basePackages = "com.themountain.api.repository", repositoryBaseClass = SearchableJpaRepository.class)
public class TheMountainApiApplication {
    public static void main(String[] args) {
        // LocalDateTime.now()와 @Scheduled를 실행 환경과 무관하게 KST 기준으로 동작시킨다.
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Seoul"));
        SpringApplication.run(TheMountainApiApplication.class, args);
    }
}
