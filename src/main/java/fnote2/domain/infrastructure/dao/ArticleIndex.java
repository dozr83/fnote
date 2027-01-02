package fnote2.domain.infrastructure.dao;

/**
 * article_index 表的一行：文件索引字段（path/pin/mtime/size）+ 文章字段（article*）。
 */
public class ArticleIndex {
    private String path;
    private String pin;
    private long mtime;
    private long size;
    private Long articleExtId;
    private Integer articleAuth;
    private String articleTitle;
    private String articleContent;
    private Long articleCreateTime;
    private Long articleModifyTime;
    private String articleType;
    private Integer articleMaturity;
    private String articleFileType;
    private int articleTextType;
    private int articleOrderNum;
    private int articleEditMode;
    private String articleWorkspace;
    private int articleTopping;
    private int articleInsurance;
    private String articleMdEditor;

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public long getMtime() {
        return mtime;
    }

    public void setMtime(long mtime) {
        this.mtime = mtime;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public Long getArticleExtId() {
        return articleExtId;
    }

    public void setArticleExtId(Long articleExtId) {
        this.articleExtId = articleExtId;
    }

    public Integer getArticleAuth() {
        return articleAuth;
    }

    public void setArticleAuth(Integer articleAuth) {
        this.articleAuth = articleAuth;
    }

    public String getArticleTitle() {
        return articleTitle;
    }

    public void setArticleTitle(String articleTitle) {
        this.articleTitle = articleTitle;
    }

    public String getArticleContent() {
        return articleContent;
    }

    public void setArticleContent(String articleContent) {
        this.articleContent = articleContent;
    }

    public Long getArticleCreateTime() {
        return articleCreateTime;
    }

    public void setArticleCreateTime(Long articleCreateTime) {
        this.articleCreateTime = articleCreateTime;
    }

    public Long getArticleModifyTime() {
        return articleModifyTime;
    }

    public void setArticleModifyTime(Long articleModifyTime) {
        this.articleModifyTime = articleModifyTime;
    }

    public String getArticleType() {
        return articleType;
    }

    public void setArticleType(String articleType) {
        this.articleType = articleType;
    }

    public Integer getArticleMaturity() {
        return articleMaturity;
    }

    public void setArticleMaturity(Integer articleMaturity) {
        this.articleMaturity = articleMaturity;
    }

    public String getArticleFileType() {
        return articleFileType;
    }

    public void setArticleFileType(String articleFileType) {
        this.articleFileType = articleFileType;
    }

    public int getArticleTextType() {
        return articleTextType;
    }

    public void setArticleTextType(int articleTextType) {
        this.articleTextType = articleTextType;
    }

    public int getArticleOrderNum() {
        return articleOrderNum;
    }

    public void setArticleOrderNum(int articleOrderNum) {
        this.articleOrderNum = articleOrderNum;
    }

    public int getArticleEditMode() {
        return articleEditMode;
    }

    public void setArticleEditMode(int articleEditMode) {
        this.articleEditMode = articleEditMode;
    }

    public String getArticleWorkspace() {
        return articleWorkspace;
    }

    public void setArticleWorkspace(String articleWorkspace) {
        this.articleWorkspace = articleWorkspace;
    }

    public int getArticleTopping() {
        return articleTopping;
    }

    public void setArticleTopping(int articleTopping) {
        this.articleTopping = articleTopping;
    }

    public int getArticleInsurance() {
        return articleInsurance;
    }

    public void setArticleInsurance(int articleInsurance) {
        this.articleInsurance = articleInsurance;
    }

    public String getArticleMdEditor() {
        return articleMdEditor;
    }

    public void setArticleMdEditor(String articleMdEditor) {
        this.articleMdEditor = articleMdEditor;
    }
}
