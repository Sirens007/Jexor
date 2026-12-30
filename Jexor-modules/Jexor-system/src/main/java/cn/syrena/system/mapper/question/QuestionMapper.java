package cn.syrena.system.mapper.question;

import cn.syrena.system.domain.question.dto.QuestionQueryDTO;
import cn.syrena.system.domain.question.Question;
import cn.syrena.system.domain.question.vo.QuestionVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

public interface QuestionMapper extends BaseMapper<Question> {

    List<QuestionVO> selectQuestionList(QuestionQueryDTO questionQueryDTO);
}
