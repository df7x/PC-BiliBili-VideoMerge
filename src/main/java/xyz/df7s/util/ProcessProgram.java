package xyz.df7s.util;

import xyz.df7s.Main;

import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;

/**
 * 处理不同运行环境下路径问题
 *
 * @author df7x
 * @version 1.0
 */
public class ProcessProgram {

    /**
     * 获取程序所在目录（兼容JAR/EXE/IDE运行）
     *
     * @return 如果是JAR文件，返回其所在目录；否则返回项目目录
     */
    public File getProgramDirectory() {
        String exeDir = System.getProperty("exe.dir");
        if (exeDir != null) {
            return new File(exeDir);
        } else {
            try {
                //  动态获取当前 Java 程序所在的 JAR 文件或 class 文件目录的绝对路径，并将其转换为标准的 URI 格式。
                File jarFile = new File(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
                return jarFile.isFile() ? jarFile.getParentFile() : new File(System.getProperty("user.dir"));
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * 处理拖拽参数（合并空格并验证路径存在性）
     *
     * @param args 接收Main方法启动函数
     * @return 当文件夹存在时返回绝对路径
     */
    public String processDraggedArgs(String[] args) {
        if (args.length == 0) return "";
        // 合并参数以处理带空格的路径
        File dir = new File(String.join(" ", args));

        return dir.exists() ? dir.getAbsolutePath() : "";
    }

    /**
     * 安全解析文件路径（处理中文和空格）
     *
     * @param file ffmpeg路径
     * @return 返回编码后的URI
     */
    public File safeResolveFile(File file) {
        // 使用URI自动处理编码问题（空格转为%20，中文转为UTF-8编码）
        URI uri = file.toURI();
        return new File(uri);
    }

}
