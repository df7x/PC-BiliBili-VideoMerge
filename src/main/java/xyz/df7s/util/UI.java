package xyz.df7s.util;

import javax.json.JsonObject;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * 程序UI交互及主要逻辑
 *
 * @author df7x
 * @version 1.0
 */

public class UI {

    /**
     * 获取文件夹数量
     *
     * @param dirPath 下载\缓存的路径
     * @return 返回子目录总数
     */
    public static long getDirAmount(String dirPath) {
        try (Stream<Path> paths = Files.walk(Paths.get(dirPath), 1)) {
            return paths.filter(Files::isDirectory).filter(path -> !path.toString().equals(dirPath)).count();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 将子目录添加到列表中备用
     *
     * @param dir 下载\缓存的路径
     * @return 返回子目录列表
     */
    public static List<Path> listSub(Path dir) {
        List<Path> dirs = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path item : stream) {
                if (Files.isDirectory(item)) {
                    dirs.add(item);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return dirs;
    }

    /**
     * 查找子目录中扩展名为.m4s的文件并添加到列表中备用
     *
     * @param parentDir 下载\缓存的路径下的子目录
     * @return 返回m4s文件列表
     */
    public static List<Path> findM4sFiles(Path parentDir) {
        List<Path> result = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(parentDir)) {
            paths.filter(Files::isRegularFile)
                    .filter(p -> p.toString().toLowerCase().endsWith(".m4s"))
                    .forEach(result::add);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 逻辑处理部分
     *
     * @param dirPath    下载\缓存的路径
     * @param ffmpegPath ffmpeg本体路径
     */
    public void userInteraction(String dirPath, String ffmpegPath) {
        VideoInfoReader videoInfoReader = new VideoInfoReader();
        DirCreate dirCreate = new DirCreate();
        M4sFileProcessor m4sFileProcessor = new M4sFileProcessor();
        ReplaceString replaceStr = new ReplaceString();
        SaveFiles saveFiles = new SaveFiles();

        final String videoType = "type";
        final String cartoon = "ogv";
        final String cartoonGroupTitle = "groupTitle";
        final String cartoonTitle = "title";
        final String userVideo = "ugc";
        final String userName = "uname";
        final String userGroupTitle = "groupTitle";
        final String userTabName = "tabName";
        final String userTitle = "title";

        System.out.println("视频数量：" + getDirAmount(dirPath));
        if (getDirAmount(dirPath) == 0) {
            System.out.println("\n文件夹中未发现视频");
        }

        List<Path> list = listSub(Path.of(dirPath));
//        System.out.println("等待处理的文件夹列表:" + list);
        for (Path subDir : list) {

            Path workJsonFile = Paths.get(subDir + "\\videoInfo.json");
//            System.out.println("队列中：" + workJsonFile);
            Path createDirPath;
            String outputFilePath = null;

            // 合并路径并处理非法字符
            if (Files.exists(workJsonFile)) {
                JsonObject obj = videoInfoReader.readVideoInfo(subDir);
                if (obj.getString(videoType).equals(cartoon)) {
                    System.out.println("\n视频类型为：番剧");

                    String processCartoonGroupTitle = replaceStr.replaceInvalidFileName(obj.getString(cartoonGroupTitle));
                    String processFileName = replaceStr.replaceInvalidFileName(obj.getString(cartoonTitle));

                    try {
                        createDirPath = Paths.get(dirPath, processCartoonGroupTitle);
                        dirCreate.createDir(createDirPath);
                        System.out.println("目录创建成功：" + createDirPath);
                        outputFilePath = createDirPath + "\\" + processFileName;
                    } catch (IOException e) {
                        System.err.println("创建目录失败: " + e.getMessage());
                    }

                } else if (obj.getString(videoType).equals(userVideo)) {
                    System.out.println("\n视频类型为：up主视频");

                    String processUserName = replaceStr.replaceInvalidFileName(obj.getString(userName));
                    String processUserGroupTitle = replaceStr.replaceInvalidFileName(obj.getString(userGroupTitle));
                    String processUserTabName = replaceStr.replaceInvalidFileName(obj.getString(userTabName));
                    String processFileName = replaceStr.replaceInvalidFileName(obj.getString(userTitle));

                    try {
                        if ((obj.getString(userGroupTitle).equals(obj.getString(userTabName))) && (obj.getString(userGroupTitle).equals(obj.getString(userTitle)))) {
                            createDirPath = Paths.get(dirPath, processUserName);
                        } else if ((obj.getString(userGroupTitle).equals(obj.getString(userTabName))) && !(obj.getString(userGroupTitle).equals(obj.getString(userTitle)))) {
                            createDirPath = Paths.get(dirPath, processUserName, processUserGroupTitle);
                        } else {
                            createDirPath = Paths.get(dirPath, processUserName, processUserGroupTitle, processUserTabName);
                        }
                        dirCreate.createDir(createDirPath);
                        System.out.println("目录创建成功：" + createDirPath);
                        outputFilePath = createDirPath + "\\" + processFileName;
                    } catch (IOException e) {
                        System.err.println("创建目录失败: " + e.getMessage());
                    }

                }

                List<Path> m4sList = findM4sFiles(subDir);
//            System.out.println("扩展名为 m4s 的文件：" + m4sList);

                //  删除音视频文件开头的9个字节以解决B站混淆
                for (Path file : m4sList) {
//                    System.out.println("等待处理的文件名：" + file.getFileName());
                    m4sFileProcessor.removeFirst9Bytes(file);
                }

                /*System.out.println("文件1：" + m4sList.get(0));
                System.out.println("文件2：" + m4sList.get(1));*/

                /*
                 *   ffmpeg 运行参数
                 * */
                String[] DEFAULT = new String[]{
                        ffmpegPath,
                        "-hide_banner", "-hwaccel", "auto",
                        "-loglevel", "error",
                        "-stats",
                        "-i", String.valueOf(m4sList.get(0)),
                        "-i", String.valueOf(m4sList.get(1)),
                        "-vcodec", "copy",
                        "-acodec", "copy",
                        outputFilePath + ".mp4",
                        "-y"
                };

//                System.out.println(Arrays.toString(DEFAULT));
                //  开始调用ffmpeg合并，并且导出
                saveFiles.outputFile(DEFAULT);

            }
        }
    }
}
