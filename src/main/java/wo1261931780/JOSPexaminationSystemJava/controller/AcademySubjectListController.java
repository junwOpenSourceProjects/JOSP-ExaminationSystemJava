package wo1261931780.JOSPexaminationSystemJava.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import wo1261931780.JOSPexaminationSystemJava.DTO.AcademySubjectListDTO;
import wo1261931780.JOSPexaminationSystemJava.DTO.StudentListDTO;
import wo1261931780.JOSPexaminationSystemJava.config.ShowResult;
import wo1261931780.JOSPexaminationSystemJava.entity.ScoreInfo;
import wo1261931780.JOSPexaminationSystemJava.entity.StudentInfo;
import wo1261931780.JOSPexaminationSystemJava.service.AcademyLineInfoService;
import wo1261931780.JOSPexaminationSystemJava.service.ScoreBakcupService;
import wo1261931780.JOSPexaminationSystemJava.service.ScoreInfoService;
import wo1261931780.JOSPexaminationSystemJava.service.StudentInfoService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.OptionalDouble;

/**
 * Created by Intellij IDEA.
 * Project:JOSP-ExaminationSystemJava
 * Package:wo1261931780.JOSPexaminationSystemJava.controller
 *
 * @author liujiajun_junw
 * @Date 2023-04-12-48  星期四
 * @description
 */
@RestController
@RequestMapping("/academy/subject")
@Slf4j
@Validated
public class AcademySubjectListController {
	
	@Autowired
	private AcademyLineInfoService academyLineInfoService;
	
	@Autowired
	private StudentInfoService studentInfoService;
	@Autowired
	private ScoreInfoService scoreInfoService;
	@Autowired
	private ScoreBakcupService scoreBakcupService;
	
	@GetMapping("/list")
	public ShowResult<Page<AcademySubjectListDTO>> showMeSubjectListPage(@RequestParam @NotNull(message = "页码不能为空") @Min(value = 1, message = "页码必须大于等于1") Integer page
			, @RequestParam @NotNull(message = "每页条数不能为空") @Min(value = 1, message = "每页条数必须大于等于1") @Max(value = 1000, message = "每页条数不能超过1000") Integer limit
			, @RequestParam @NotBlank(message = "排序字段不能为空") String sort
			, String studentName, String subjectCode, String isChecked) {
		Page<AcademySubjectListDTO> academySubjectListDTOPage = new Page<>();
		academySubjectListDTOPage.setCurrent(page);
		academySubjectListDTOPage.setSize(limit);
		AcademySubjectListDTO academySubjectListDTO = new AcademySubjectListDTO();
		// 首先查询学生表，
		LambdaQueryWrapper<StudentInfo> studentInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
		studentInfoLambdaQueryWrapper.eq(StudentInfo::getSubjectCode, "030500");// 先用马克思学院的测试
		studentInfoLambdaQueryWrapper.like(StudentInfo::getRemark, "拟录取");// 只看录取
		// 获取专业对应的所有学生编号
		List<StudentInfo> studentInfoList = studentInfoService.list(studentInfoLambdaQueryWrapper);
		ArrayList<ScoreInfo> scoreInfos = new ArrayList<>();
		// 根据编号查询所有成绩
		for (StudentInfo studentInfo : studentInfoList) {
			ScoreInfo scoreInfo = scoreInfoService.getById(studentInfo.getId());
			if (scoreInfo != null) {
				scoreInfos.add(scoreInfo);
			}
		}
		// 成绩统计为list,计算各科均分,最高最低分
		int[] checkedAverageScore = new int[scoreInfos.size()];
		for (int i = 0; i < scoreInfos.size(); i++) {
			checkedAverageScore[i] = scoreInfos.get(i).getScoreTotalFirst();
		}
		OptionalDouble average = Arrays.stream(checkedAverageScore).average();
		academySubjectListDTO.setCheckedAverageScore(average);
		// 如果没有复试成绩,补充查询backup表
		
		
		return ShowResult.sendSuccess(academySubjectListDTOPage);
	}
	
}
