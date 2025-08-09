package xyz.df7s;

import xyz.df7s.util.ExitProgram;
import xyz.df7s.util.ProcessProgram;
import xyz.df7s.util.UI;

import java.io.File;

/**
 * Main方法入口
 * <br/>
 * 检测ffmpeg与启动参数
 *
 * @author df7x
 * @version 1.0
 */
public class Main {

    private static final String FFMPEG_PATH = "ffmpeg/ffmpeg.exe";

    public static void main(String[] args) {
        ProcessProgram program = new ProcessProgram();

        UI ui = new UI();

        try {
            File programDir = program.getProgramDirectory();
            File ffmpegPath = program.safeResolveFile(new File(programDir, FFMPEG_PATH));

            String ffmpegAbsolutePath = ffmpegPath.getAbsolutePath();
            if (!new File(ffmpegAbsolutePath).exists()) {
                System.out.println("\nffmpeg程序不存在，请检查程序目录结构完整性或ffmpeg目录下是否有ffmpeg.exe\n\nErrorPath：" + ffmpegAbsolutePath);
                ExitProgram.exit();
            }

            String draggedPath = program.processDraggedArgs(args);
//            draggedPath = "D:\\bv_download";
            if (draggedPath == null) {
                System.out.println("错误：未拖拽有效文件夹！");
                ExitProgram.exit();
            } else {

                System.out.println("\n正在导入的文件夹: " + draggedPath);
                ui.userInteraction(draggedPath, ffmpegAbsolutePath);
                ExitProgram.exit();
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

}
