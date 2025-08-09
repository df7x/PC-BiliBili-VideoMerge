package xyz.df7s.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * 导出视频文件
 *
 * @author df7x
 * @version 1.0
 */

public class SaveFiles {
    private static volatile Process process;

    /**
     * 接收参数并传递启动ffmpeg合并音视频
     *
     * @param command 包含ffmpeg路径，参数，输入输出路径的数组
     */
    public void outputFile(String[] command) {
        try {
            long startTime = System.currentTimeMillis();
            process = new ProcessBuilder(command).redirectErrorStream(true).start();

            // 注册 Ctrl+C 钩子
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                if (process != null && process.isAlive()) {
                    process.destroyForcibly();
                    System.out.println("\n已终止 ffmpeg");
                }
            }));

            Thread outputThread = getThread();

            // 主线程等待
            process.waitFor(); // 恢复等待
            long endTime = System.currentTimeMillis();
            System.out.println("\n\n导出完毕\n耗时：" + (endTime - startTime) / 1000.0 + "秒，请按下回车键退出程序");

            outputThread.join();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 负责监听并打印输出ffmpeg状态日志
     */
    private static Thread getThread() {
        Thread outputThread = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.printf("\rffmpeg状态: %s", line);
                    System.out.flush();
                }
            } catch (IOException e) {
                if (!e.getMessage().contains("Stream closed")) throw new RuntimeException(e);
            }
        });
        outputThread.start();
        return outputThread;
    }
}
