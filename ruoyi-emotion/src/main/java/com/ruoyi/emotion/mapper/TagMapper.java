package com.ruoyi.emotion.mapper;

import java.util.List;
import com.ruoyi.emotion.domain.Tag;
import org.apache.ibatis.annotations.Mapper;

/**
 * 我的标签Mapper接口
 *
 * @author ruoyi
 * @date 2025-12-02
 */
@Mapper
public interface TagMapper
{
    /**
     * 查询我的标签
     *
     * @param tagId 我的标签主键
     * @return 我的标签
     */
    public Tag selectTagByTagId(Long tagId);

    /**
     * 查询我的标签列表
     *
     * @param tag 我的标签
     * @return 我的标签集合
     */
    public List<Tag> selectTagList(Tag tag);

    /**
     * 新增我的标签
     *
     * @param tag 我的标签
     * @return 结果
     */
    public int insertTag(Tag tag);

    /**
     * 修改我的标签
     *
     * @param tag 我的标签
     * @return 结果
     */
    public int updateTag(Tag tag);

    /**
     * 删除我的标签
     *
     * @param tagId 我的标签主键
     * @return 结果
     */
    public int deleteTagByTagId(Long tagId);

    /**
     * 批量删除我的标签
     *
     * @param tagIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTagByTagIds(Long[] tagIds);
}
