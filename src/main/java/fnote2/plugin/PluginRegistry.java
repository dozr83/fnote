package fnote2.plugin;

import fnote2.common.event.EventHandler;
import fnote2.domain.extension.impl.query.single.WorkSpaceFilter;
import fnote2.domain.extension.impl.query.view.WorkSpaceViewFilter;
import fnote2.domain.extension.query.ArticleViewFilter;
import fnote2.domain.extension.query.CplArticleFilter;

import java.util.List;
import java.util.Map;

/**
 * 插件注册表（链组装器）：集中注册全部插件，向外输出完整的过滤链/事件链。
 * 插件与内核件（WorkSpaceFilter/WorkSpaceViewFilter，被 ArticleLoad 静态直调）在此就地组装。
 * @author dozr83
 */
public class PluginRegistry {
    private final PluginContext context = new PluginContext();

    private final ContentRenderPlugin contentRender = new ContentRenderPlugin(context);
    private final PicBedPlugin picBed = new PicBedPlugin(context);
    private final SecurityPlugin security = new SecurityPlugin(context);
    private final WordSearchPlugin wordSearch = new WordSearchPlugin(context);
    private final GitPlugin git = new GitPlugin(context);

    /**
     * 单篇文章过滤链（按业务 buId 分组），对应原 cplArticleFilterMap
     */
    public Map<String, List<CplArticleFilter>> singleFilterMap() {
        return Map.of(
                // lastEdit：WorkSpaceFilter 为内核件（ArticleLoad 静态直调），留内核就地组装
                "lastEdit", List.of(security.insurance(false), new WorkSpaceFilter(), security.decrypt()),
                "globalSearch", List.of(security.decrypt(), wordSearch.wordSearchFilter(), security.insurance(true), new WorkSpaceFilter()),
                // 数据分析使用
                "articlesQueryAll", List.of(security.decrypt())
        );
    }

    /**
     * 文章渲染过滤链，顺序敏感不可调整，对应原 articleViewQuery.filterList
     */
    public List<ArticleViewFilter> viewFilters() {
        return List.of(
                contentRender.mdFilter(),
                picBed.picBedFilter(),
                contentRender.mobileFitFilter(),
                contentRender.localHerfFilter(),
                // WorkSpaceViewFilter 为内核件（ArticleLoad 静态直调），留内核就地组装
                new WorkSpaceViewFilter()
        );
    }

    /**
     * 事件处理链，对应原 eventCenter.eventHandlers
     */
    public List<EventHandler> eventHandlers() {
        return List.of(git.handler());
    }
}
