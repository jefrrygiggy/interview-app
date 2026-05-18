package com.interview.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.interview.entity.Inbox;

import java.util.List;
import java.util.Map;

public interface InboxService extends IService<Inbox> {

    Inbox capture(String content, String sourceTask);

    List<Inbox> listPending();

    Map<String, Object> convert(Long id, String convertTo);

    void dismiss(Long id);
}
