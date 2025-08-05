package com.mcx.backendapi.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mcx.backendapi.common.BaseResponse;
import com.mcx.backendapi.common.ErrorCode;
import com.mcx.backendapi.common.ResultUtils;
import com.mcx.backendapi.exception.ThrowUtils;
import com.mcx.backendapi.model.dto.chat_message.ChatMessageQueryRequest;
import com.mcx.backendapi.model.entity.ChatMessage;
import com.mcx.backendapi.service.ChatMessageService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;


@RestController
@RequestMapping("/message")
public class ChatMessageController {

    @Resource
    private ChatMessageService chatMessageService;


    /**
     * 分页获取我与某人的历史聊天记录
     *
     * @return
     */
    @PostMapping("/getMessageHistory")
    public BaseResponse<Page<ChatMessage>> getMessageHistory(@RequestBody ChatMessageQueryRequest chatMessageQueryRequest) {
        ThrowUtils.throwIf(chatMessageQueryRequest == null, ErrorCode.PARAMS_ERROR);

        long current = chatMessageQueryRequest.getCurrent();
        long pageSize = chatMessageQueryRequest.getPageSize();
        Page<ChatMessage> pageData = chatMessageService
                .page(new Page<>(current, pageSize), chatMessageService.getQueryWrapper(chatMessageQueryRequest));

        //第一次获取，将此人与对方的聊天消息，全部置为已读
        if (current == 1) {
            Long myMemberId = chatMessageQueryRequest.getMyMemberId();
            Long youMemberId = chatMessageQueryRequest.getYouMemberId();
            chatMessageService.updateMessageRead(youMemberId, myMemberId);
        }
        return ResultUtils.success(pageData);
    }


}
