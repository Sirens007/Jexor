package cn.syrena.system.controller.question;

import cn.syrena.common.core.controller.BaseController;
import cn.syrena.common.core.domain.TableDataInfo;
import cn.syrena.system.domain.question.dto.QuestionQueryDTO;
import cn.syrena.system.domain.question.vo.QuestionVO;
import cn.syrena.system.service.question.IQuestionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/question")
@Tag(name = "题目管理接口")
public class QuestionController extends BaseController {

    @Autowired
    private IQuestionService iQuestionService;

    @GetMapping("/list")
    public TableDataInfo list(QuestionQueryDTO questionQueryDTO) {
        return getTableDataInfo(iQuestionService.list(questionQueryDTO));
    }
}
