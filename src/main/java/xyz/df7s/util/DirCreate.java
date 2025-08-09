package xyz.df7s.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 目录创建
 * @author df7x
 * @version 1.0
 * */
public class DirCreate {
    /**
     * 递归创建目录，包括所有不存在的父目录。
     * @param dir 要创建的目录路径
     */
    public void createDir(Path dir) throws IOException {
        Files.createDirectories(dir);
    }
}
