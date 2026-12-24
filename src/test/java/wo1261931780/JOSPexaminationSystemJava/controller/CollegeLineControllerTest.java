package wo1261931780.JOSPexaminationSystemJava.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import wo1261931780.JOSPexaminationSystemJava.entity.CollegeLine;
import wo1261931780.JOSPexaminationSystemJava.service.CollegeLineService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CollegeLineController.class)
class CollegeLineControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CollegeLineService collegeLineService;

	@Test
	void listSuccessReturnsPage() throws Exception {
		CollegeLine line = new CollegeLine();
		line.setSubjectClass("工学");
		line.setDegreeType("学硕");
		Page<CollegeLine> page = new Page<>(1, 10);
		page.setTotal(1);
		page.setRecords(List.of(line));
		when(collegeLineService.page(any(), any())).thenReturn(page);

		mockMvc.perform(get("/college/line/list")
						.param("page", "1")
						.param("limit", "10")
						.param("sort", "0")
						.param("subjectClass", "工学"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(20000))
				.andExpect(jsonPath("$.data.total").value(1))
				.andExpect(jsonPath("$.data.records[0].subjectClass").value("工学"));
	}

	@Test
	void listWithLimitOverMaxFailsValidation() throws Exception {
		mockMvc.perform(get("/college/line/list")
						.param("page", "1")
						.param("limit", "1001")
						.param("sort", "0"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(0))
				.andExpect(jsonPath("$.msg").value("每页条数不能超过1000"));
		verify(collegeLineService, never()).page(any(), any());
	}

	@Test
	void listWithMissingPageReturnsError() throws Exception {
		mockMvc.perform(get("/college/line/list")
						.param("limit", "10")
						.param("sort", "0"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(0))
				.andExpect(jsonPath("$.msg").value("缺少必填参数: page"));
	}

	@Test
	void listWithNonNumericLimitReturnsError() throws Exception {
		mockMvc.perform(get("/college/line/list")
						.param("page", "1")
						.param("limit", "abc")
						.param("sort", "0"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(0))
				.andExpect(jsonPath("$.msg").value("参数格式不正确: limit"));
	}

	@Test
	void listWhenServiceThrowsReturnsUnifiedError() throws Exception {
		when(collegeLineService.page(any(), any())).thenThrow(new RuntimeException("db down"));

		mockMvc.perform(get("/college/line/list")
						.param("page", "1")
						.param("limit", "10")
						.param("sort", "0"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(0))
				.andExpect(jsonPath("$.msg").value("系统异常,请稍后重试: db down"));
	}

	@Test
	void insertOrUpdateSuccess() throws Exception {
		when(collegeLineService.insertOrUpdate(any())).thenReturn(true);

		mockMvc.perform(post("/college/line/insertOrUpdate")
						.param("subjectClass", "工学")
						.param("degreeType", "学硕")
						.param("scoreTotal", "300"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(20000))
				.andExpect(jsonPath("$.data.subjectClass").value("工学"))
				.andExpect(jsonPath("$.data.scoreTotal").value(300));
	}
}
