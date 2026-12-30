package cn.syrena.system.service.question;


import cn.syrena.common.core.domain.TableDataInfo;
import cn.syrena.system.domain.question.dto.QuestionQueryDTO;
import cn.syrena.system.domain.question.vo.QuestionVO;

import java.util.List;

public interface IQuestionService {
    List<QuestionVO> list(QuestionQueryDTO questionQueryDTO);
}
