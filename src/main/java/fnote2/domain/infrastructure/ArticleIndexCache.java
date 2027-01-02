package fnote2.domain.infrastructure;

import fnote2.common.PathService;
import fnote2.domain.entity.ArticleAuthEnum;
import fnote2.domain.entity.ArticleContent;
import fnote2.domain.entity.ArticleOrganize;
import fnote2.domain.entity.CplArticle;
import fnote2.domain.infrastructure.dao.ArticleIndex;
import fnote2.domain.infrastructure.dao.ArticleIndexDao;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * 文章索引缓存：落盘在 configDir/articleIndex.db 的 SQLite 单文件库，仅一张 article_index 表。
 * <p>
 * 表里每行是一篇文章（路径、mtime/size、解析出的标题/正文/分类信息）。
 * 每个 pin 上次核对磁盘的时间记在内存里（首次访问时扫一次用户目录）；
 * 距上次核对满 5 分钟才遍历用户目录比对 mtime/size，
 * 只解析新增或变化的文件、删除已消失的记录。查询时按传入的 rootPath 过滤出对应子树。
 * 打开单篇正文仍由调用方直接读磁盘，内容永远实时。
 * 数据库读写走 MyBatis DAO（{@link ArticleIndexDao}），解析统一复用
 * {@link ArticleRepositoryByFile#analysisCplArticle(File, String)}。
 */
public class ArticleIndexCache {
    private static final Logger log = LoggerFactory.getLogger(ArticleIndexCache.class);

    /** 磁盘比对间隔：5 分钟 */
    private static final long REFRESH_INTERVAL_MS = 5 * 60 * 1000L;

    private PathService pathService;
    private ArticleIndexDao articleIndexDao;
    private boolean schemaReady;
    /** 各 pin 上次核对磁盘的时间（毫秒） */
    private final Map<String, Long> lastScanTimes = new HashMap<>();

    /** 列出 rootPath 下的文章：按用户目录建全量索引，查询时按 rootPath 过滤出对应子树 */
    public Stream<CplArticle> streamCplArticles(String pin, Path rootPath) {
        List<CplArticle> cplArticles = loadCplArticles(pin);
        if (rootPath == null) {
            return cplArticles.stream();
        }
        String prefix = dirPrefix(rootPath);
        return cplArticles.stream().filter(a -> {
            String p = a.getNoteFileStr();
            return p.equals(rootPath.toString()) || p.startsWith(prefix);
        });
    }

    /**
     * 取该 pin 全部文章。距上次核对满 5 分钟才比对磁盘，
     * 无论是否刷新，最后只查一次库返回。
     */
    private synchronized List<CplArticle> loadCplArticles(String pin) {
        ensureSchema();
        Long lastScanTime = lastScanTimes.get(pin);
        if (lastScanTime == null || System.currentTimeMillis() - lastScanTime >= REFRESH_INTERVAL_MS) {
            try {
                refresh(pin);
            } catch (Exception e) {
                //刷新失败仍返回旧缓存，下次访问再试
                log.warn("refresh article index failed, pin={}", pin, e);
            }
        }
        return articleIndexDao.selectByPin(pin).stream()
                .map(ArticleIndexCache::toCplArticle).toList();
    }

    /** 首次使用时建库目录与表结构 */
    private void ensureSchema() {
        if (schemaReady) {
            return;
        }
        try {
            Files.createDirectories(pathService.getConfigDir());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        articleIndexDao.createTableIfNotExists();
        articleIndexDao.createIndexIfNotExists();
        schemaReady = true;
    }

    /** 扫用户目录比对 mtime/size，只解析新增或变化的文件 */
    private void refresh(String pin) {
        Path root = pathService.getUserDir(pin);
        if (root == null || Files.notExists(root)) {
            //目录不在时保留原有缓存，不推进时间戳
            return;
        }
        List<ArticleIndex> cachedIndexes = articleIndexDao.selectByPin(pin);
        long now = System.currentTimeMillis();
        Map<String, FileStamp> onDisk = scanDisk(root);
        Map<String, FileStamp> cached = new HashMap<>();
        for (ArticleIndex index : cachedIndexes) {
            cached.put(index.getPath(), new FileStamp(index.getMtime(), index.getSize()));
        }

        List<ArticleIndex> changedList = new ArrayList<>();
        for (Map.Entry<String, FileStamp> entry : onDisk.entrySet()) {
            String path = entry.getKey();
            FileStamp stamp = entry.getValue();
            if (stamp.equals(cached.get(path))) {
                continue;
            }
            ArticleIndex index = parseCplArticle(path, pin, stamp);
            if (index != null) {
                changedList.add(index);
            }
        }

        List<String> deletes = cachedIndexes.stream()
                .map(ArticleIndex::getPath)
                .filter(path -> !onDisk.containsKey(path))
                .toList();

        articleIndexDao.upsertAll(changedList);
        if (!deletes.isEmpty()) {
            articleIndexDao.deleteByPaths(deletes);
        }
        lastScanTimes.put(pin, now);
        log.info("article index refreshed: pin={}, disk={}, changed={}, delete={}",
                pin, onDisk.size(), changedList.size(), deletes.size());
    }

    /** 遍历目录，只收集文章文件的 mtime/size，不读正文 */
    private static Map<String, FileStamp> scanDisk(Path rootPath) {
        Map<String, FileStamp> stamps = new HashMap<>();
        try (Stream<Path> paths = Files.walk(rootPath)) {
            paths.filter(ArticleRepositoryByFile::isArticleFile).forEach(p -> {
                try {
                    BasicFileAttributes attrs = Files.readAttributes(p, BasicFileAttributes.class);
                    stamps.put(p.toString(), new FileStamp(attrs.lastModifiedTime().toMillis(), attrs.size()));
                } catch (IOException e) {
                    log.warn("stat failed: {}", p, e);
                }
            });
        } catch (IOException e) {
            throw new UncheckedIOException("walk article dir failed: " + rootPath, e);
        }
        return stamps;
    }

    /** 解析单篇并转成行；失败返回 null（这一篇跳过，其它照常更新） */
    private static ArticleIndex parseCplArticle(String path, String pin, FileStamp stamp) {
        try {
            CplArticle cplArticle = ArticleRepositoryByFile.analysisCplArticle(new File(path), pin);
            return cplArticle == null ? null : toArticleIndex(path, pin, stamp, cplArticle);
        } catch (Exception e) {
            log.warn("parse article failed: {}", path, e);
            return null;
        }
    }

    /** CplArticle → ArticleIndex；正文按文件原样保存（加密文章仍是密文，解密在缓存之后） */
    private static ArticleIndex toArticleIndex(String path, String pin, FileStamp stamp, CplArticle cplArticle) {
        ArticleIndex index = new ArticleIndex();
        index.setPath(path);
        index.setPin(pin);
        index.setMtime(stamp.mtime());
        index.setSize(stamp.size());
        index.setArticleExtId(cplArticle.getExtId());
        ArticleContent content = cplArticle.getArticleContent();
        if (content != null) {
            index.setArticleAuth(content.authEnum() == null ? null : content.authEnum().getAuthCode());
            index.setArticleTitle(content.title());
            index.setArticleContent(content.content());
        }
        index.setArticleCreateTime(cplArticle.getCreateTime() == null ? null : cplArticle.getCreateTime().getTime());
        index.setArticleModifyTime(cplArticle.getModifyTime() == null ? null : cplArticle.getModifyTime().getTime());
        index.setArticleType(cplArticle.getType());
        ArticleOrganize organize = cplArticle.getArticleOrganize();
        if (organize != null) {
            index.setArticleMaturity(organize.getMaturity());
            index.setArticleFileType(organize.getFileType());
            index.setArticleTextType(organize.getTextType());
            index.setArticleOrderNum(organize.getOrderNum());
            index.setArticleEditMode(organize.getEditMode());
            index.setArticleWorkspace(organize.getWorkspace());
            index.setArticleTopping(organize.isTopping() ? 1 : 0);
            index.setArticleInsurance(organize.isInsurance() ? 1 : 0);
            index.setArticleMdEditor(organize.getMdEditor());
        }
        return index;
    }

    /** ArticleIndex → CplArticle；内容保持原样，由调用方按需要解密 */
    private static CplArticle toCplArticle(ArticleIndex index) {
        CplArticle cplArticle = new CplArticle();
        cplArticle.setNoteFileStr(index.getPath());
        cplArticle.setFile(new File(index.getPath()));
        cplArticle.setPin(index.getPin());
        cplArticle.setExtId(index.getArticleExtId());
        if (index.getArticleCreateTime() != null) {
            cplArticle.setCreateTime(new Date(index.getArticleCreateTime()));
        }
        if (index.getArticleModifyTime() != null) {
            cplArticle.setModifyTime(new Date(index.getArticleModifyTime()));
        }
        if (StringUtils.isNotBlank(index.getArticleType())) {
            cplArticle.setType(index.getArticleType());
        }
        ArticleAuthEnum auth = index.getArticleAuth() == null ? null : ArticleAuthEnum.getInsByAuthCode(index.getArticleAuth());
        cplArticle.setArticleContent(new ArticleContent(auth, index.getArticleTitle(), index.getArticleContent()));

        ArticleOrganize organize = new ArticleOrganize();
        organize.setMaturity(index.getArticleMaturity());
        organize.setFileType(index.getArticleFileType());
        organize.setTextType(index.getArticleTextType());
        organize.setOrderNum(index.getArticleOrderNum());
        organize.setEditMode(index.getArticleEditMode());
        organize.setWorkspace(index.getArticleWorkspace());
        organize.setTopping(index.getArticleTopping() == 1);
        organize.setInsurance(index.getArticleInsurance() == 1);
        organize.setMdEditor(index.getArticleMdEditor());
        cplArticle.setArticleOrganize(organize);
        return cplArticle;
    }

    /** 目录路径补尾部分隔符，用于前缀匹配时避免 /a/b 命中 /a/bc */
    private static String dirPrefix(Path dir) {
        String s = dir.toString();
        return s.endsWith(File.separator) ? s : s + File.separator;
    }

    public void setPathService(PathService pathService) {
        this.pathService = pathService;
    }

    public void setArticleIndexDao(ArticleIndexDao articleIndexDao) {
        this.articleIndexDao = articleIndexDao;
    }

    /** 文件的 mtime 与大小 */
    private record FileStamp(long mtime, long size) {
    }
}
