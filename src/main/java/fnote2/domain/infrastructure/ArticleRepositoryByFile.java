package fnote2.domain.infrastructure;

import fnote2.common.util.*;
import fnote2.domain.entity.ArticleAuthEnum;
import fnote2.domain.entity.ArticleContent;
import fnote2.domain.entity.ArticleOrganize;
import fnote2.domain.entity.CplArticle;
import fnote2.common.domain.IExtMap;
import fnote2.common.PathService;
import fnote2.domain.config.FlyContext;
import fnote2.user.domain.entity.BaseDomain;
import fnote2.user.domain.entity.IdPin;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author dozr83
 */
public class ArticleRepositoryByFile implements ArticleRepository {
    private static final Logger log = LoggerFactory.getLogger(ArticleRepositoryByFile.class);
    //控制修改的时候是否使用缓存
    private PathService pathService;
    private ArticleIndexCache articleIndexCache;
    private static final String PATH_DRAFT = "draft";
    private static final String MD_SPLIT_START = "<!-- " + "-~".repeat(10);
    private static final String MD_SPLIT_END = "-->";


    private Path getDraftFilePath(String pin, String filename, Long id) {
        return pathService.getUserDir(pin).resolve(PATH_DRAFT).resolve(DateUtil.getDateStr4Name(new Date()) + filename);
    }


    private String getFileName(CplArticle cplArticle) {
        String fileName = cplArticle.getArticleContent().title()
                .replaceAll("[*\\\\#_]", "") // 使用字符类简化替换
                .trim();
        return fileName + (cplArticle.getArticleContent().authEnum().equals(ArticleAuthEnum.REAL_OPEN) ? ".f.md" : ".flyNote");
    }

    private String getUpdateFileName(CplArticle cplArticle, File file) {
        String fileName = FileUtil.getNameWithoutSuffix(file);
        if (file.getName().endsWith(".f.md")) {
            fileName = file.getName().substring(0, file.getName().length() - 5);
        }
        return fileName + (cplArticle.getArticleContent().authEnum().equals(ArticleAuthEnum.REAL_OPEN) ? ".f.md" : ".flyNote");
    }

    @Override
    public <R> R streamCplArticles(String pin, Path rootPath, Function<Stream<CplArticle>, R> action) {
        if (articleIndexCache != null) {
            return articleIndexCache.streamCplArticles(pin, rootPath, action);
        }
        try {
            //用户目录不存在时直接返回空流（如 admin 从未写过文章，目录未创建）
            if (Files.notExists(rootPath)) {
                return action.apply(Stream.empty());
            }
            try (Stream<Path> paths = Files.walk(rootPath)) {
                return action.apply(paths
                        .filter(ArticleRepositoryByFile::isArticleFile)
                        .map(p -> ArticleRepositoryByFile.analysisCplArticle(p.toFile(), pin))
                        .filter(Objects::nonNull));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /** 通过文件名识别文章：跳过 draft，只认 .flyNote / .md */
    public static boolean isArticleFile(Path path) {
        String name = path.getFileName().toString();
        return !name.equals(PATH_DRAFT) && (name.endsWith(".flyNote") || name.endsWith(".md"));
    }


    @Override
    public String insertCplArticle(CplArticle cplArticle) {
        return RepositoryException.wrapperR(() -> {
            //如果没有ID，设置ID
            if (cplArticle.getExtId() == null) {
                cplArticle.setExtId(System.currentTimeMillis());
            }

            /**计算保存路径*/
            Path articlePath;
            var fileName = getFileName(cplArticle);
            String pin = cplArticle.getPin();
            String currentWorkRootPathStr = FlyContext.getCurrentWorkRootPath(cplArticle.getPin());
            if (StringUtils.isEmpty(currentWorkRootPathStr)) {
                //没有指定目录，保存默认目录
                articlePath = this.getArticleDefaultPath(pin, "").resolve(fileName);
            } else {
                articlePath = Path.of(currentWorkRootPathStr).resolve(fileName);
            }

            //保存博客
            String articleJson = getArticleJson(cplArticle);
            if (Files.exists(articlePath)) {
                throw new RepositoryException("article already exists:" + articlePath);
            }
            if (Files.notExists(articlePath.getParent())) Files.createDirectories(articlePath.getParent());
            Files.writeString(articlePath, articleJson);
            cplArticle.setNoteFileStr(articlePath.toString());
            return articlePath.toString();
        });
    }

    @Override
    public void deleteCplArticleById(IdPin idPin) {
        RepositoryException.wrapper(() -> {
            var path = Path.of(idPin.getNoteFileStr());
            draft(idPin.getPin(), path.toFile(), null);
            Files.deleteIfExists(path);
        });
    }

    public void draft(String pin, File file, Long id) throws Exception {
        if (StringUtils.isNotBlank(pin)) {
            Path draftPath = getDraftFilePath(pin, file.getName(), id);
            if (Files.notExists(draftPath.getParent())) Files.createDirectories(draftPath.getParent());
            Files.writeString(draftPath, Files.readString(file.toPath()));
        }
    }

    @Override
    public void updateCplArticle(CplArticle cplArticle) {
        RepositoryException.wrapper(() -> {
            if (cplArticle.getExtId() == null) {
                cplArticle.setExtId(System.currentTimeMillis());
            }
            var path = Path.of(cplArticle.getNoteFileStr());
            //从文件系统更新
            File file = path.toFile();

            //写入草稿
            draft(cplArticle.getPin(), file, cplArticle.getExtId());

            //再次匹配ID，防止误修改
            String articleJson = getArticleJson(cplArticle);
            String newStoreFileName = getUpdateFileName(cplArticle, file);
            //文件名不变，直接覆盖写文件
            if (newStoreFileName.equals(file.getName())) {
                Files.writeString(file.toPath(), articleJson);
                cplArticle.setNoteFileStr(file.toPath().toString());
            } else { //文件名改变，重命名文件，再覆盖写文件
                var newFilePath = file.toPath().getParent().resolve(newStoreFileName);
                if (Files.exists(newFilePath)) {
                    throw new FileAlreadyExistsException(newFilePath.toString());
                }
                Files.move(file.toPath(), newFilePath);
                Files.writeString(newFilePath, articleJson);
                cplArticle.setNoteFileStr(newFilePath.toString());
            }
        });
    }

    private static String getArticleJson(CplArticle cplArticle) {
        var articleDo = new ArticleDo(cplArticle);
        var articleJson = JsonUtils.writeValueAsString(articleDo);
        if (cplArticle.getArticleContent().authEnum().equals(ArticleAuthEnum.REAL_OPEN)) {
            //非加密专有格式
            var articleJsonBuilder = new StringBuilder();
            articleJsonBuilder.append(cplArticle.getArticleContent().title()).append(StringConst.LF);
            articleJsonBuilder.append(cplArticle.getArticleContent().content()).append(StringConst.LF);

            //拼接.f.md文件的补充信息
            articleJsonBuilder.append(MD_SPLIT_START).append(StringConst.LF);
            //清除内容和标题
            articleDo.setContent("").setTitle("");
            articleJsonBuilder.append(JsonUtils.writeValueAsString(articleDo)).append(StringConst.LF);
            articleJsonBuilder.append(MD_SPLIT_END).append(StringConst.LF);

            articleJson = articleJsonBuilder.toString();
        }
        return articleJson;
    }

    /**
     * 不使用缓存内容，会使用缓存索引
     */
    @Override
    public CplArticle getCplArticleById4Edit(IdPin idPin) {
        if (idPin.getNoteFileStr() != null) {
            //通过文章路径获取
            return RepositoryException.wrapperR(() -> {
                var path = Path.of(idPin.getNoteFileStr());
                return analysisCplArticle(path.toFile(), idPin.getPin());
            });
        } else {
            throw new UnsupportedOperationException();
        }
    }

    public static CplArticle analysisCplArticle(File file, String pin) {
        String str = null;
        try {
            str = Files.readString(file.toPath());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Path path = file.toPath();

        //flynote加密格式
        if (file.getName().endsWith(".flyNote") && str.startsWith("{")) {
            var articleDo = JsonUtils.readValue(str, ArticleDo.class);
            var cplArticle = articleDo.buildCplArticle(path);
            cplArticle.setFile(file);
            return cplArticle;
        }

        //.f.md格式
        if ((file.getName().endsWith(".flyNote") && !str.startsWith("{")) || file.getName().endsWith(".f.md")) {
            //从MD的附加信息解析组织信息，不带标题和内容
            String[] arrs = str.split(MD_SPLIT_START);
            if(arrs.length>=2){
                String titleAndContent = arrs[0];
                String json = arrs[1].replaceAll(MD_SPLIT_END, "");
                var articleDo = JsonUtils.readValue(json, ArticleDo.class);
                var cplArticle = articleDo.buildCplArticle(path);

                //补充标题和内容
                cplArticle.setArticleContent(ArticleContent.buildArticleContent(cplArticle.getArticleContent().authEnum(), titleAndContent, StringUtils.LF));
                cplArticle.setFile(file);
                return cplArticle;
            }
        }

        //文本文件解析
        if (!FileUtil.isImg(file)) {
            BasicFileAttributes attrs = null;
            try {
                attrs = Files.readAttributes(path, BasicFileAttributes.class);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            ArticleContent articleContent = ArticleContent.buildArticleContent(ArticleAuthEnum.REAL_OPEN, str, StringUtils.LF);
            CplArticle cplArticle = new CplArticle(articleContent, null).setPin(pin).setCreateTime(new Date(attrs.creationTime().toMillis())).setModifyTime(new Date(file.lastModified()));
            var articleOrganize = new ArticleOrganize().setFileType("other").setTextType(ArticleOrganize.TYPE_MD).setEditMode(ArticleOrganize.EDITMODE_EDIT).setMaturity(100);
            cplArticle.setArticleOrganize(articleOrganize);
            cplArticle.setNoteFileStr(path.toString());
            cplArticle.setType("md");
            if (file.getName().endsWith(".md")) {
                articleOrganize.setMdEditor(ArticleOrganize.ORGANIZE_MDEDITOR_TEXT);
            }
            cplArticle.setFile(file);
            return cplArticle;
        }
        throw new RuntimeException("Unsupported file format");
    }

    @Override
    public CplArticle getCplArticleById4View(IdPin idPin) {
        return getCplArticleById4Edit(idPin);
    }

    @Override
    public CplArticle getCplArticleById4ViewById(String pin, Path rootPath, long id) {
        List<CplArticle> cplArticles = this.streamCplArticles(pin, rootPath, articles ->
                articles.filter(cplArticle -> cplArticle.getExtId() != null && id == cplArticle.getExtId())
                        .collect(Collectors.toList()));
        CplArticle cplArticle = cplArticles.size() > 0 ? cplArticles.get(0) : null;
        if (cplArticle == null) {
            return null;
        }
        if (articleIndexCache != null) {
            //正文直接读磁盘单文件，保证内容实时正确
            File file = new File(cplArticle.getNoteFileStr());
            return file.exists() ? analysisCplArticle(file, pin) : null;
        }
        return cplArticle;
    }

    /**
     * Created by dozr83 on 2020/2/8.
     */
    private static class ArticleDo extends BaseDomain<ArticleDo> {
        protected Long id;
        private int open;
        private String title;
        private String content;
        private ArticleOrganizeDo organizeDo;

        public ArticleDo() {
        }

        public ArticleDo(CplArticle cplArticle) {
            ArticleContent articleContent = cplArticle.getArticleContent();
            ArticleOrganizeDo articleOrganizeDo = new ArticleOrganizeDo().setEditor(cplArticle.getArticleOrganize().getTextType()).setEditMode(cplArticle.getArticleOrganize().getEditMode()).setMaturity(cplArticle.getArticleOrganize().getMaturity());
            articleOrganizeDo.getExtMap().put("workspace", cplArticle.getArticleOrganize().getWorkspace());
            articleOrganizeDo.getExtMap().put("topping", "" + cplArticle.getArticleOrganize().isTopping());
            articleOrganizeDo.getExtMap().put("insurance", "" + cplArticle.getArticleOrganize().isInsurance());
            articleOrganizeDo.getExtMap().put("mdEditor", cplArticle.getArticleOrganize().getMdEditor());

            this.setId(cplArticle.getExtId()).setPin(cplArticle.getPin()).setCreateTime(cplArticle.getCreateTime()).setModifyTime(cplArticle.getModifyTime()).setOpen(articleContent.authEnum().getAuthCode()).setTitle(articleContent.title()).setContent(articleContent.content()).setOrganizeDo(articleOrganizeDo);
        }

        public CplArticle buildCplArticle(Path path) {
            ArticleContent articleContent = new ArticleContent(ArticleAuthEnum.getInsByAuthCode(this.open), title, content);
            CplArticle cplArticle = new CplArticle(articleContent, null).setPin(this.getPin()).setCreateTime(this.getCreateTime()).setModifyTime(this.getModifyTime());
            var articleOrganize = new ArticleOrganize().setTextType(organizeDo.getEditor()).setEditMode(organizeDo.getEditMode()).setMaturity(organizeDo.getMaturity());
            articleOrganize.setWorkspace(organizeDo.getExtMap().get("workspace"));
            articleOrganize.setTopping(Boolean.valueOf(organizeDo.getExtMap().get("topping")));
            articleOrganize.setInsurance(Boolean.valueOf(organizeDo.getExtMap().get("insurance")));
            articleOrganize.setMdEditor(organizeDo.getExtMap().get("mdEditor"));
            cplArticle.setExtId(this.getId());
            cplArticle.setArticleOrganize(articleOrganize);
            cplArticle.setNoteFileStr(path.toString());
            return cplArticle;
        }

        public ArticleDo setId(Long id) {
            this.id = id;
            return this;
        }

        public int getOpen() {
            return open;
        }

        public ArticleDo setOpen(int open) {
            this.open = open;
            return this;
        }

        public String getTitle() {
            return title;
        }

        public ArticleDo setTitle(String title) {
            this.title = title;
            return this;
        }

        public String getContent() {
            return content;
        }

        public ArticleDo setContent(String content) {
            this.content = content;
            return this;
        }

        public void setOrganizeDo(ArticleOrganizeDo organizeDo) {
            this.organizeDo = organizeDo;
        }

        public ArticleOrganizeDo getOrganizeDo() {
            return organizeDo;
        }

        public Long getId() {
            return id;
        }
    }

    private static class ArticleOrganizeDo implements IExtMap<ArticleOrganizeDo> {
        // 成熟度
        private Integer maturity;
        // 父博客ID
        private Long parentId;
        // 编辑器选择
        private int editor;
        private int orderNum = 100;
        //0普通编辑 1 追加
        private int editMode;
        private Map<String, String> extMap = new HashMap<>();

        public Integer getMaturity() {
            return maturity;
        }

        public ArticleOrganizeDo setMaturity(Integer maturity) {
            this.maturity = maturity;
            return this;
        }

        @Deprecated
        public Long getParentId() {
            return parentId;
        }

        @Deprecated
        public ArticleOrganizeDo setParentId(Long parentId) {
            this.parentId = parentId;
            return this;
        }

        public int getEditor() {
            return editor;
        }

        public ArticleOrganizeDo setEditor(int editor) {
            this.editor = editor;
            return this;
        }

        public int getOrderNum() {
            return orderNum;
        }

        public ArticleOrganizeDo setOrderNum(int orderNum) {
            this.orderNum = orderNum;
            return this;
        }

        public int getEditMode() {
            return editMode;
        }

        public ArticleOrganizeDo setEditMode(int editMode) {
            this.editMode = editMode;
            return this;
        }

        @Override
        public Map<String, String> getExtMap() {
            return extMap;
        }

        public ArticleOrganizeDo setExtMap(Map<String, String> extMap) {
            this.extMap = extMap;
            return this;
        }
    }

    public Path getArticleDefaultPath(String pin, String userLabel) {
        return pathService.getUserDir(pin).resolve("default");
    }

    public void setPathService(PathService pathService) {
        this.pathService = pathService;
    }

    public void setArticleIndexCache(ArticleIndexCache articleIndexCache) {
        this.articleIndexCache = articleIndexCache;
    }
}
