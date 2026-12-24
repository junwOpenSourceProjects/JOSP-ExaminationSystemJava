package wo1261931780.JOSPexaminationSystemJava.controller;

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
import wo1261931780.JOSPexaminationSystemJava.entity.CollegeLine;
import wo1261931780.JOSPexaminationSystemJava.entity.NationalLine;
import wo1261931780.JOSPexaminationSystemJava.entity.ReviewList;
import wo1261931780.JOSPexaminationSystemJava.service.CollegeLineService;
import wo1261931780.JOSPexaminationSystemJava.service.NationalLineService;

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
@RequestMapping("/college/line")
@Validated
public class CollegeLineController {
	@Autowired
	private CollegeLineService collegeLineService;
	
	@GetMapping("/list")
	public ShowResult<Page<CollegeLine>> showMeAllNationalLinePage(@RequestParam @NotNull(message = "页码不能为空") @Min(value = 1, message = "页码必须大于等于1") Integer page
			, @RequestParam @NotNull(message = "每页条数不能为空") @Min(value = 1, message = "每页条数必须大于等于1") @Max(value = 1000, message = "每页条数不能超过1000") Integer limit
			, @RequestParam @NotBlank(message = "排序字段不能为空") String sort
			, String subjectClass, String degreeType) {
		Page<CollegeLine> pageInfo = new Page<>();// 页码，每页条数
		pageInfo.setCurrent(page);// 当前页
		pageInfo.setSize(limit);// 每页条数
		LambdaQueryWrapper<CollegeLine> lambdaQueryWrapper = new LambdaQueryWrapper<>();
		lambdaQueryWrapper.like(CollegeLine::getSubjectClass, subjectClass);
		lambdaQueryWrapper.like(CollegeLine::getDegreeType, degreeType);
		if ("0".equals(sort)) {
			lambdaQueryWrapper.orderByAsc(CollegeLine::getDegreeType).orderByDesc(CollegeLine::getScoreTotal);
		} else {
			lambdaQueryWrapper.orderByAsc(CollegeLine::getDegreeType).orderByAsc(CollegeLine::getScoreTotal);
		}
		
		Page<CollegeLine> testPage = collegeLineService.page(pageInfo, lambdaQueryWrapper);
		return ShowResult.sendSuccess(testPage);
	}
	
	@PostMapping("/insertOrUpdate")
	public ShowResult<CollegeLine> insertOrUpdateCollegeLineService(@Valid CollegeLine collegeLine) {
		boolean saveOrUpdate = collegeLineService.insertOrUpdate(collegeLine);
		if (saveOrUpdate) {
			return ShowResult.sendSuccess(collegeLine);
		} else {
			return ShowResult.sendError("保存失败");
		}
	}
}
