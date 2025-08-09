package xyz.df7s.util;

/**
 * 处理路径中可能存在的非法字符
 *
 * @author df7s
 * @version 1.0
 */

public class ReplaceString {
    /**
     * 替换Windows禁止的字符为破折号
     *
     * @param fileName 文件名
     * @return 修改后字符串
     */
    public String replaceInvalidFileName(String fileName) {
        // Windows禁止的字符
        String illegalChars = "[\\\\/:*?\"<>|]";
        // 替换为破折号
        String safeName = fileName.replaceAll(illegalChars, "-");

        // 文件名不能以空格或句点结尾，替换掉末尾的空格或句点
        safeName = safeName.replaceAll("[ .]+$", "");

        return safeName;
    }
}
