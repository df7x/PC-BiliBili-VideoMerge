package xyz.df7s.util;

import javax.json.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 读取视频信息
 */
public class VideoInfoReader {
    /**
     * 读取videoInfo.json文件并返回json值
     *
     * @param dir 下载\缓存的路径下的子路径
     * @return 返回json值
     */
    public JsonObject readVideoInfo(Path dir) {
        Path jsonPath = dir.resolve("videoInfo.json");
        try (JsonReader reader = Json.createReader(Files.newBufferedReader(jsonPath))) {
            return reader.readObject();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
