package fnote2.plugin;

import fnote2.applicaion.service.TreeCache;
import fnote2.application.git.GitUtil;
import fnote2.common.event.AlterEvent;
import fnote2.common.event.EventHandler;
import fnote2.domain.entity.ArticleEventObj;

/**
 * Git 插件：文章变更后刷新树缓存并异步提交 Git
 * @author dozr83
 */
public class GitPlugin {
    private final PluginContext context;

    public GitPlugin(PluginContext context) {
        this.context = context;
    }

    public EventHandler<ArticleEventObj> handler() {
        return new GitHandler();
    }

    // ==================== 原 GitHandler ====================
    public static class GitHandler implements EventHandler<ArticleEventObj> {
        @Override
        public void doHandle(AlterEvent<ArticleEventObj> alterEvent) {
            ArticleEventObj eventObj = alterEvent.getEventObj();
            if ("article".equals(eventObj.getDomain())) {
                if (ArticleEventObj.EDIT == eventObj.getOpCode()
                        || ArticleEventObj.DELETE == eventObj.getOpCode()
                        || ArticleEventObj.INSERT == eventObj.getOpCode()) {
                }
            }
            TreeCache.clear(eventObj.getPin());

            GitUtil.asynPullAndCommitGit("GitHandler");
        }
    }
}
