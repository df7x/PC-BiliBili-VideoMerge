package xyz.df7s.util;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * 提供一个退出程序的工具类
 * @author df7s
 * @version 1.0
 */
public class ExitProgram {
    private static final Scanner scanner = new Scanner(System.in);

    /**
     * 通过监听用户输入，用户直接按回车时程序退出。
     * */
    public static void exit() {
        System.out.println("\n直接按回车退出程序。");
        while (true) {
            String line;
            try {
                line = scanner.nextLine();
            } catch (NoSuchElementException e) {
                System.exit(0);
                return;
            }
            if (line.isEmpty()) {
                System.exit(0);
            }
        }
    }
}
