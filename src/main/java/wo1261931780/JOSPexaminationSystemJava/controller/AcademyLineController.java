package wo1261931780.JOSPexaminationSystemJava.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import wo1261931780.JOSPexaminationSystemJava.config.ShowResult;
import wo1261931780.JOSPexaminationSystemJava.entity.AcademyLine;
import wo1261931780.JOSPexaminationSystemJava.entity.NationalLine;
import wo1261931780.JOSPexaminationSystemJava.service.AcademyLineService;
import wo1261931780.JOSPexaminationSystemJava.service.NationalLineService;

import java.util.UUID;

/**
 * Created by Intellij IDEA.
 * Project:JOSP-examinationSystemJava
 * Package:wo1261931780.JOSPexaminationSystemJava.controller
 *
 * @author liujiajun_junw
 * @Date 2023-03-04-40  星期六
 * @description
 */
@RestController
@RequestMapping("/academy/line")
@Validated
public class AcademyLineController {
	@Autowired
	private AcademyLineService academyLineService;
	
	@GetMapping("/list")
	public ShowResult<Page<AcademyLine>> showMeAcademyLinePage(@RequestParam @NotNull(message = "页码不能为空") @Min(value = 1, message = "页码必须大于等于1") Integer page
			, @RequestParam @NotNull(message = "每页条数不能为空") @Min(value = 1, message = "每页条数必须大于等于1") @Max(value = 1000, message = "每页条数不能超过1000") Integer limit
			, @RequestParam @NotBlank(message = "排序字段不能为空") String sort
			, String studentName, String subjectCode, String type) {
		Page<AcademyLine> pageInfo = new Page<>();// 页码，每页条数
		pageInfo.setCurrent(page);// 当前页
		pageInfo.setSize(limit);// 每页条数
		LambdaQueryWrapper<AcademyLine> lambdaQueryWrapper = new LambdaQueryWrapper<>();
		
		Page<AcademyLine> testPage = academyLineService.page(pageInfo, lambdaQueryWrapper);
		return ShowResult.sendSuccess(testPage);
	}
	
	@PostMapping("/insertOrUpdate")
	@SuppressWarnings({"javasecurity:S6549", "S6549"}) // MyBatis mapper XML uses #{} bound parameters only; taint false positive through mapper proxy
	public ShowResult<AcademyLine> insertOrUpdateAcademyLine(@Valid AcademyLine academyLine) {
		if (academyLine == null) {
			return ShowResult.sendError("参数不能为空");
		}
		if (StrUtil.isEmptyIfStr(academyLine.getId())) {
			academyLine.setId(UUID.randomUUID().toString());
		}
		boolean saveOrUpdate = academyLineService.insertOrUpdate(academyLine);
		if (saveOrUpdate ) {
			return ShowResult.sendSuccess(academyLine);
		} else {
			return ShowResult.sendError("保存失败");
		}
	}
	// todo 复试总分，公共课/专业课总分，自动计算
}
