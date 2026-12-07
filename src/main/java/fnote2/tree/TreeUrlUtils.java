package fnote2.tree;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * @author dozr83
 */
public class TreeUrlUtils {

    private static final String ARTICLE_LIST_URL = "/article/list?buId=lastEdit&rootPath=";
    private static final String ARTICLE_VIEW_URL = "/article/info?noteFileStr=";
    private static final String ARTICLE_EDIT_URL = "/articleMaintain/toEditArticle?edithome=list&noteFileStr=";
    private static final String BROWSER_FOLDER_URL = "/browser/list?sort=1&currDir=";
    private static final String BROWSER_FILE_URL = "/viewFile?absolutePath=";

    private TreeUrlUtils() {}

    public static String buildFolderUrl(File file, String sceneName) {
        String path = file.getAbsolutePath();
        return switch (sceneName) {
            case "articles", "viewArticle" -> ARTICLE_LIST_URL + URLEncoder.encode(path, StandardCharsets.UTF_8);
            case "editArticle" -> "";
            case "browser" -> BROWSER_FOLDER_URL + URLEncoder.encode(path, StandardCharsets.UTF_8);
            default -> ARTICLE_LIST_URL + URLEncoder.encode(path, StandardCharsets.UTF_8);
        };
    }

    public static String buildFileUrl(File file, String sceneName) {
        String path = file.getAbsolutePath();
        return switch (sceneName) {
            case "articles", "viewArticle" -> ARTICLE_VIEW_URL + URLEncoder.encode(path, StandardCharsets.UTF_8);
            case "editArticle" -> ARTICLE_EDIT_URL + URLEncoder.encode(path, StandardCharsets.UTF_8);
            case "browser" -> BROWSER_FILE_URL + URLEncoder.encode(path, StandardCharsets.UTF_8);
            default -> ARTICLE_VIEW_URL + URLEncoder.encode(path, StandardCharsets.UTF_8);
        };
    }

    public static String buildBrowserUrl(File file) {
        if (file.isDirectory()) {
            return BROWSER_FOLDER_URL + URLEncoder.encode(file.getAbsolutePath(), StandardCharsets.UTF_8);
        } else {
            return BROWSER_FILE_URL + URLEncoder.encode(file.getAbsolutePath(), StandardCharsets.UTF_8);
        }
    }
}
