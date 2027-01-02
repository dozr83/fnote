CREATE TABLE IF NOT EXISTS article_index (
    path TEXT PRIMARY KEY,           -- 文章文件绝对路径
    pin TEXT,                        -- 所属用户
    mtime INTEGER,                   -- 文件修改时间（毫秒），用于比对是否变化
    size INTEGER,                    -- 文件大小（字节），用于比对是否变化
    article_ext_id INTEGER,          -- 文章业务 id
    article_auth INTEGER,            -- 文章密级 authCode
    article_title TEXT,              -- 文章标题
    article_content TEXT,            -- 文章正文（含组织信息，用于列表徽章/全文搜索）
    article_create_time INTEGER,     -- 文章自身的创建时间（毫秒）
    article_modify_time INTEGER,     -- 文章自身的修改时间（毫秒）
    article_type TEXT,               -- 文章类型，如 flyNote
    article_maturity INTEGER,        -- 文章成熟度
    article_file_type TEXT,          -- 文章文件类型
    article_text_type INTEGER,       -- 文章文本类型
    article_order_num INTEGER,       -- 文章排序号
    article_edit_mode INTEGER,       -- 文章编辑模式
    article_workspace TEXT,          -- 文章所属工作空间
    article_topping INTEGER,         -- 文章是否置顶 0/1
    article_insurance INTEGER,       -- 文章是否保险文章 0/1
    article_md_editor TEXT           -- 文章 Markdown 编辑器类型
);

CREATE INDEX IF NOT EXISTS idx_article_index_pin ON article_index(pin);
