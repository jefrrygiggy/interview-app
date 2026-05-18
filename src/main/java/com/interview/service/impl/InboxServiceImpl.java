package com.interview.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.interview.entity.Inbox;
import com.interview.entity.Question;
import com.interview.mapper.InboxMapper;
import com.interview.mapper.QuestionMapper;
import com.interview.service.InboxService;
import com.interview.service.ReviewScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InboxServiceImpl extends ServiceImpl<InboxMapper, Inbox> implements InboxService {

    private final InboxMapper inboxMapper;
    private final QuestionMapper questionMapper;
    private final ReviewScheduleService reviewScheduleService;

    @Override
    public Inbox capture(String content, String sourceTask) {
        Inbox inbox = new Inbox();
        inbox.setContent(content);
        inbox.setSourceTask(sourceTask);
        inbox.setStatus("PENDING");
        inboxMapper.insert(inbox);
        return inbox;
    }

    @Override
    public List<Inbox> listPending() {
        return inboxMapper.selectList(
                new LambdaQueryWrapper<Inbox>()
                        .eq(Inbox::getStatus, "PENDING")
                        .orderByDesc(Inbox::getCreatedAt));
    }

    @Override
    @Transactional
    public Map<String, Object> convert(Long id, String convertTo) {
        Inbox inbox = inboxMapper.selectById(id);
        if (inbox == null) {
            throw new IllegalArgumentException("记录不存在");
        }

        if ("QUESTION".equals(convertTo)) {
            Question question = new Question();
            question.setQuestionText(inbox.getContent());
            question.setStatus("UNKNOWN");
            question.setSource("MANUAL");
            questionMapper.insert(question);

            reviewScheduleService.createSchedule(question.getId());

            inbox.setStatus("CONVERTED");
            inbox.setConvertedTo("QUESTION");
            inbox.setConvertedId(question.getId());
            inboxMapper.updateById(inbox);

            return Map.of("questionId", question.getId(), "message", "已转为题目并加入复习队列");
        }

        inbox.setStatus("CONVERTED");
        inbox.setConvertedTo(convertTo);
        inboxMapper.updateById(inbox);
        return Map.of("message", "已转换");
    }

    @Override
    public void dismiss(Long id) {
        Inbox inbox = inboxMapper.selectById(id);
        if (inbox != null) {
            inbox.setStatus("DISMISSED");
            inboxMapper.updateById(inbox);
        }
    }
}
