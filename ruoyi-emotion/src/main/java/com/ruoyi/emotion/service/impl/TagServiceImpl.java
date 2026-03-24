package com.ruoyi.emotion.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.emotion.mapper.TagMapper;
import com.ruoyi.emotion.domain.Tag;
import com.ruoyi.emotion.service.ITagService;

/**
 * 我的标签Service业务层处理
 *
 * @author ruoyi
 * @date 2025-12-02
 */
@Service
public class TagServiceImpl implements ITagService
{
    @Autowired
    private TagMapper tagMapper;

    /**
     * 查询我的标签
     *
     * @param tagId 我的标签主键
     * @return 我的标签
     */
    @Override
    public Tag selectTagByTagId(Long tagId)
    {
        return tagMapper.selectTagByTagId(tagId);
    }

    /**
     * 查询我的标签列表
     *
     * @param tag 我的标签
     * @return 我的标签
     */
    @Override
    public List<Tag> selectTagList(Tag tag)
    {
        return tagMapper.selectTagList(tag);
    }

    /**
     * 新增我的标签
     *
     * @param tag 我的标签
     * @return 结果
     */
    @Override
    public int insertTag(Tag tag)
    {
        return tagMapper.insertTag(tag);
    }

    /**
     * 修改我的标签
     *
     * @param tag 我的标签
     * @return 结果
     */
    @Override
    public int updateTag(Tag tag)
    {
        return tagMapper.updateTag(tag);
    }

    /**
     * 批量删除我的标签
     *
     * @param tagIds 需要删除的我的标签主键
     * @return 结果
     */
    @Override
    public int deleteTagByTagIds(Long[] tagIds)
    {
        return tagMapper.deleteTagByTagIds(tagIds);
    }

    /**
     * 删除我的标签信息
     *
     * @param tagId 我的标签主键
     * @return 结果
     */
    @Override
    public int deleteTagByTagId(Long tagId)
    {
        return tagMapper.deleteTagByTagId(tagId);
    }
}
