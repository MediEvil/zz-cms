package com.chestnut;

import com.chestnut.contentcore.execution.ScheduledScriptExecution;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 启动程序
 * 
 * @author 兮玥
 * @email 190785909@qq.com
 */
@SpringBootApplication
@EnableScheduling //开启定时任务
public class ChestnutApplication {
	
	public static void main(String[] args) {
		long s = System.currentTimeMillis();
		System.setProperty("spring.devtools.restart.enabled", "false ");
		SpringApplication.run(ChestnutApplication.class, args);
		//定时生成脚本文件所需代码
		ScheduledScriptExecution.ScheduledScript();
		System.out.println("ChestnutApplication startup, cost: " + (System.currentTimeMillis() - s) + "ms");
	}
}
