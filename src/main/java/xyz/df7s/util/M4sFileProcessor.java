package xyz.df7s.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;

/**
 * 处理PC端B站视频混淆
 * @author df7s
 * @version 1.0
 * */
public class M4sFileProcessor {
    /**
     * 剔除文件头前9个字节，恢复正常文件
     * @author df7x
     * @param filePath 文件路径
     * */
    public void removeFirst9Bytes(Path filePath) {
        try {
            byte[] fileContent = Files.readAllBytes(filePath);
            if (fileContent.length > 9) {
                byte[] newContent = Arrays.copyOfRange(fileContent, 9, fileContent.length);
                Files.write(filePath, newContent, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
            } else {
                System.out.println("文件大小不足 9 字节，无法删除前 9 个字节。");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}
