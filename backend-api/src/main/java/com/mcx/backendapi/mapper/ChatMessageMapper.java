package com.mcx.backendapi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mcx.backendapi.model.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
}
