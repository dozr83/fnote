package fnote2.plugin;

import fnote2.domain.extension.query.ArticleViewFilter;
import fnote2.domain.view.ArticleView;
import fnote2.domain.config.FlyContext;
import fnote2.common.web.HtmlUtil;
import fnote2.domain.config.FlyConfig;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 图床插件：图片路径替换（本地图床 / 绝对路径）
 * @author dozr83
 */
public class PicBedPlugin {
    private final PluginContext context;

    public PicBedPlugin(PluginContext context) {
        this.context = context;
    }

    public ArticleViewFilter picBedFilter() {
        return new PicBedFilter();
    }

    // ==================== 原 PicBedFilter ====================
    public static class PicBedFilter implements ArticleViewFilter {
        private boolean replace2Local = false;
        private Map<String, String> orignToReplese4Local = new HashMap<>();


        public PicBedFilter() {
            orignToReplese4Local.put("http://" + FlyConfig.siteDomain + "/", "http://" + FlyConfig.localSiteHost + "/");
        }

        @Override
        public void filter(ArticleView articleView, FlyContext flyContext) {
            String content = articleView.getHtml();

            //replace local picture host
            if (!FlyConfig.onLine && replace2Local) {
                for (Map.Entry<String, String> orignToRepleseEntry : orignToReplese4Local.entrySet()) {
                    content = content.replaceAll(orignToRepleseEntry.getKey(), orignToRepleseEntry.getValue());
                }
            }

            //replace absolute img path
            List<String> srcList = HtmlUtil.getSrcFromImagTag(articleView.getHtml());
            for (String src : srcList) {
                //absolute src path
                Path srcPath = Path.of(articleView.getCplArticle().getNoteFileStr()).getParent().resolve(URLDecoder.decode(src, StandardCharsets.UTF_8));
                if (Files.exists(srcPath)) {
                    //replace src with absolute src
                    content = content.replaceAll(src, URLEncoder.encode(srcPath.toString(), StandardCharsets.UTF_8));
                }
            }
            articleView.setHtml(content);
        }
    }
}
