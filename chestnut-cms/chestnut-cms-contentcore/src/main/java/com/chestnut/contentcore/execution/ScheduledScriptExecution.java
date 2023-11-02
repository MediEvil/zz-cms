package com.chestnut.contentcore.execution;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@SpringBootApplication
@Component
public class ScheduledScriptExecution {

    public static void ScheduledScript() {
        // 添加日志输出
        System.out.println("Scheduled task is running...");
        // 创建一个定时执行的线程池
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

        // 定时执行.sh文件
        scheduler.scheduleAtFixedRate(() -> {
            try {
                // 指定.sh文件所在目录
                String directoryPath = "/usr/local/rsync/";

                // 获取目录下的所有.sh文件
                File directory = new File(directoryPath);
                File[] scriptFiles = directory.listFiles((dir, name) -> name.endsWith(".sh"));

                for (File scriptFile : scriptFiles) {
                    // 创建进程构建器
                    ProcessBuilder processBuilder = new ProcessBuilder("sh", scriptFile.getAbsolutePath());

                    // 启动进程
                    Process process = processBuilder.start();

                    // 等待进程执行完成
                    int exitCode = process.waitFor();

                    // 打印进程执行结果
                    System.out.println("Script " + scriptFile.getName() + " exit code: " + exitCode);
                }
            } catch (IOException | InterruptedException e) {
                e.printStackTrace();
            }
        }, 0, 1, TimeUnit.MINUTES); // 每分钟执行一次

        // 在这里添加其他代码或等待输入以保持应用程序运行
    }

}
