package cn.syrena.system.service.question.impl;


import cn.syrena.system.domain.question.dto.QuestionQueryDTO;
import cn.syrena.system.domain.question.vo.QuestionVO;
import cn.syrena.system.mapper.question.QuestionMapper;
import cn.syrena.system.service.question.IQuestionService;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionServiceImpl implements IQuestionService {

    @Autowired
    private QuestionMapper questionMapper;

    @Override
    public List<QuestionVO> list(QuestionQueryDTO questionQueryDTO) {
        PageHelper.startPage(questionQueryDTO.getPageNum(), questionQueryDTO.getPageSize());
        return questionMapper.selectQuestionList(questionQueryDTO);
    }
}
