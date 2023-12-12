package com.vitals.livechatservice;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing

@RequiredArgsConstructor
@ComponentScan(basePackages = {"com.vitals.livechatservice"})
public class LivechatserviceApplication {

	public static void main(String[] args) {
		SpringApplication.run(LivechatserviceApplication.class, args);
	}

}
