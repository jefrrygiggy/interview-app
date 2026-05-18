package com.interview.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.interview.entity.InterviewNote;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InterviewNoteMapper extends BaseMapper<InterviewNote> {
}
