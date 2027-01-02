package fnote2.domain.infrastructure.dao;

import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * article_index 表的 DAO，SQL 见 resources/mapper/ArticleIndexDao.xml。
 */
public interface ArticleIndexDao {
    /** 建 article_index 表 */
    void createTableIfNotExists();

    /** 建 pin 索引 */
    void createIndexIfNotExists();

    /** 取该 pin 全部文章行 */
    List<ArticleIndex> selectByPin(@Param("pin") String pin);

    /** 批量 INSERT OR REPLACE */
    void upsertBatch(@Param("rows") List<ArticleIndex> rows);

    /** 按路径删除已消失的文章 */
    void deleteByPaths(@Param("paths") List<String> paths);

    /** 分批写入，避免单条 SQL 参数超过 SQLite 上限 */
    default void upsertAll(List<ArticleIndex> rows) {
        int batchSize = 40;
        for (int i = 0; i < rows.size(); i += batchSize) {
            upsertBatch(rows.subList(i, Math.min(i + batchSize, rows.size())));
        }
    }
}
