package fnote2.plugin;

import fnote2.domain.config.FlyConfig;
import fnote2.domain.extension.query.ArticleViewFilter;
import fnote2.domain.view.ArticleView;
import fnote2.domain.view.CommonMdDecorator;
import fnote2.domain.view.MobileViewDecorator;
import fnote2.domain.config.FlyContext;
import org.apache.commons.lang3.StringUtils;

/**
 * 内容渲染插件：Markdown 渲染、移动端适配、本地链接替换
 * @author dozr83
 */
public class ContentRenderPlugin {
    private final PluginContext context;

    public ContentRenderPlugin(PluginContext context) {
        this.context = context;
    }

    public ArticleViewFilter mdFilter() {
        return new MdFilter();
    }

    public ArticleViewFilter mobileFitFilter() {
        return new MobileFitFilter();
    }

    public ArticleViewFilter localHerfFilter() {
        return new LocalHerfFilter();
    }

    // ==================== 原 MdFilter ====================
    public static class MdFilter implements ArticleViewFilter {
        @Override
        public void filter(ArticleView articleView, FlyContext flyContext) {
            if (articleView.getCplArticle().getArticleOrganize().isMdType()) {
                articleView.setHtml(covertOriginal2Html(articleView.getHtml(), flyContext));
            }

        }

        public String covertOriginal2Html(String originalText, FlyContext flyContext) {
            //长度小于1000,不展示导航树
            if (originalText.length() < 1000) {
                return CommonMdDecorator.parse(originalText);
            }
            if (flyContext != null) {
                if (!flyContext.getClientConfig().isFullScreen()) {
    //                String pageTreeStr = TreeService.getPageTreeStr(originalText);
                    originalText = repleaseAnchor(originalText);
    //                return "目录<br/>" + pageTreeStr + CommonMdDecorator.parse(originalText);
                    return CommonMdDecorator.parse(originalText);

                }
            }

            return CommonMdDecorator.parse(originalText);
        }

        public static String repleaseAnchor(String mdStr) {
            var stringBuilder = new StringBuilder();
            var id = 1;
            for (String lineStr : mdStr.split(StringUtils.LF)) {
                //替换为href
                if (lineStr.startsWith("###### ")) {

                } else if (lineStr.startsWith("##### ")) {


                } else if (lineStr.startsWith("#### ")) {


                } else if (lineStr.startsWith("### ")) {
                    stringBuilder.append("<h3 id='section-").append(id).append("'>").append(lineStr.replaceAll("###", "").trim()).append("</h3>").append(StringUtils.LF).append(StringUtils.LF);
                    id++;
                    continue;
                } else if (lineStr.startsWith("## ")) {
                    stringBuilder.append("<h2 id='section-").append(id).append("'>").append(lineStr.replaceAll("##", "").trim()).append("</h2>").append(StringUtils.LF).append(StringUtils.LF);
                    id++;
                    continue;
                } else if (lineStr.startsWith("# ")) {
                    stringBuilder.append("<h2 id='section-").append(id).append("'>").append(lineStr.replaceAll("#", "").trim()).append("</h2>").append(StringUtils.LF).append(StringUtils.LF);
                    id++;
                    continue;

                }
                //原文拼接
                stringBuilder.append(lineStr).append(StringUtils.LF);
            }
            return stringBuilder.toString();
        }

    }

    // ==================== 原 MobileFitFilter ====================
    public static class MobileFitFilter implements ArticleViewFilter {
        @Override
        public void filter(ArticleView articleView, FlyContext flyContext) {
    //        if (flyContext.isMobileSite()) {
    //            articleView.setHtml(MobileViewDecorator.optimizView(articleView.getHtml()));
    //        }
            articleView.setHtml(MobileViewDecorator.optimizView(articleView.getHtml()));

        }


    }

    // ==================== 原 LocalHerfFilter ====================
    public static class LocalHerfFilter implements ArticleViewFilter {
        @Override
        public void filter(ArticleView articleView, FlyContext flyContext) {
            if (!FlyConfig.onLine) {
                articleView.setHtml(articleView.getHtml().replace(FlyConfig.siteDomain + "/", FlyConfig.localSiteHost + "/"));
            }
        }
    }
}
