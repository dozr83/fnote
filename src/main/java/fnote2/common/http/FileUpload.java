package fnote2.common.http;

import fnote2.common.util.DateUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.fileupload2.core.DiskFileItem;
import org.apache.commons.fileupload2.core.DiskFileItemFactory;
import org.apache.commons.fileupload2.jakarta.JakartaServletFileUpload;

import java.nio.file.Path;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

/**
 * 文件操作  dozr83  14-2-4 Time: 上午12:43 To
 * 无Spring版本，逻辑完全不变
 * @author dozr83
 */
public class FileUpload {

    // 完全等价 Spring 的上传解析器
    private static final JakartaServletFileUpload fileUpload = new JakartaServletFileUpload(DiskFileItemFactory.builder().get());

    public static String uploadFile(HttpServletRequest request, Path currPath, long sizeMaxM) throws Exception {
        // 如果不是文件上传，则返回
        var isMultipart = fileUpload.isMultipartContent(request);
        if (!isMultipart) {
            return "not file upload";
        }

        // 图片地址 ，相对于webroot的
        var relativeWebRootPath = "";

        // 允许上传的文件格式的列表
        final var allpict = new String[]{".jpg", ".zip", ".jpeg", ".gif", ".jpeg", ".png", ".bmp", ".JPG", ".JPGE", ".GIF", ".JPEG", ".PNG",
                ".BMP"};

        var tempPath = request.getSession().getServletContext().getRealPath("/temp");
        List<DiskFileItem> fileItems = fileUpload.parseRequest(request);

        // ======================
        // 完全等价原来的逻辑
        // ======================
        Iterator<DiskFileItem> iter = fileItems.iterator();
        while (iter.hasNext()) {
            DiskFileItem fileItem = iter.next();

            // 跳过普通表单字段（完全等价原来的 isFormField）
            if (fileItem.isFormField()) {
                continue;
            }

            String fileName = fileItem.getName();
            long size = fileItem.getSize();
            if ((fileName == null || fileName.isEmpty()) && size == 0) {
                continue;
            }

            var fileTypeName = getFileType(allpict, fileName);
            var picPath = "iknowData" + fileTypeName;
            var savePath = Path.of(currPath.toString(), fileName);
            var file = savePath.toFile();
            relativeWebRootPath = "pic/" + picPath;

            // 完全等价 transferTo
            fileItem.write(file.toPath());
            return file.getAbsolutePath();
        }

        return "";
    }

    public static String uploadFileNewName(HttpServletRequest request, Path currPath, long sizeMaxM) throws Exception {
        var isMultipart = fileUpload.isMultipartContent(request);
        if (!isMultipart) {
            return "not file upload";
        }

        var relativeWebRootPath = "";
        final var allpict = new String[]{".jpg", ".zip", ".jpeg", ".gif", ".jpeg", ".png", ".bmp", ".JPG", ".JPGE", ".GIF", ".JPEG", ".PNG",
                ".BMP"};

        var tempPath = request.getSession().getServletContext().getRealPath("/temp");
        List<DiskFileItem> fileItems = fileUpload.parseRequest(request);

        Iterator<DiskFileItem> iter = fileItems.iterator();
        while (iter.hasNext()) {
            DiskFileItem fileItem = iter.next();

            if (fileItem.isFormField()) {
                continue;
            }

            String fileName = fileItem.getName();
            long size = fileItem.getSize();
            if ((fileName == null || fileName.isEmpty()) && size == 0) {
                continue;
            }

            var fileTypeName = getFileType(allpict, fileName);
            var picPath = "iknowData" + fileTypeName;
            var savePath = Path.of(currPath.toString(), fileName);

            if ("clipBoardDefault.png".equals(fileName)) {
                savePath = Path.of(currPath.toString(), DateUtil.getDateStr4Name(new Date()) + ".png");
            }

            var file = savePath.toFile();
            relativeWebRootPath = "pic/" + picPath;

            fileItem.write(file.toPath());
            return file.getAbsolutePath();
        }

        return "";
    }

    private static String getFileType(final String[] allpict, String fileName) {
        String fileTypeName = fileName.substring(fileName.lastIndexOf("."));
        if (fileName.endsWith(".tar.gz")) {
            fileTypeName = ".tar.gz";
        }
        boolean picge = false;
        for (String sin : allpict) {
            if (fileTypeName.trim().equalsIgnoreCase(sin)) {
                picge = true;
            }
        }
        return fileTypeName;
    }
}