package wo1261931780.JOSPexaminationSystemJava.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import wo1261931780.JOSPexaminationSystemJava.entity.College;
import wo1261931780.JOSPexaminationSystemJava.service.CollegeService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CollegeController.class)
class CollegeControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CollegeService collegeService;

	private College sampleCollege() {
		College college = new College();
		college.setAcademyCode("001");
		college.setAcademyName("计算机学院");
		return college;
	}

	@Test
	void listSuccessReturnsPage() throws Exception {
		Page<College> page = new Page<>(1, 10);
		page.setTotal(1);
		page.setRecords(List.of(sampleCollege()));
		when(collegeService.page(any(), any())).thenReturn(page);

		mockMvc.perform(get("/college/list")
						.param("page", "1")
						.param("limit", "10")
						.param("sort", "id")
						.param("academyName", "计算机"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(20000))
				.andExpect(jsonPath("$.data.total").value(1))
				.andExpect(jsonPath("$.data.records[0].academyName").value("计算机学院"));
	}

	@Test
	void listWithZeroPageFailsValidation() throws Exception {
		mockMvc.perform(get("/college/list")
						.param("page", "0")
						.param("limit", "10")
						.param("sort", "id"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(0))
				.andExpect(jsonPath("$.msg").value("页码必须大于等于1"));
		verify(collegeService, never()).page(any(), any());
	}

	@Test
	void listWithBlankSortFailsValidation() throws Exception {
		mockMvc.perform(get("/college/list")
						.param("page", "1")
						.param("limit", "10")
						.param("sort", " "))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(0))
				.andExpect(jsonPath("$.msg").value("排序字段不能为空"));
	}

	@Test
	void insertOrUpdateSuccess() throws Exception {
		when(collegeService.insertOrUpdate(any())).thenReturn(true);

		mockMvc.perform(post("/college/insertOrUpdate")
						.param("academyCode", "001")
						.param("academyName", "计算机学院"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(20000))
				.andExpect(jsonPath("$.data.academyCode").value("001"))
				.andExpect(jsonPath("$.data.academyName").value("计算机学院"));
	}

	@Test
	void insertOrUpdateWithoutAcademyNameFailsValidation() throws Exception {
		mockMvc.perform(post("/college/insertOrUpdate")
						.param("academyCode", "001"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(0))
				.andExpect(jsonPath("$.msg").value("学院名称不能为空"));
		verify(collegeService, never()).insertOrUpdate(any());
	}

	@Test
	void insertOrUpdateSaveFailureReturnsError() throws Exception {
		when(collegeService.insertOrUpdate(any())).thenReturn(false);

		mockMvc.perform(post("/college/insertOrUpdate")
						.param("academyCode", "001")
						.param("academyName", "计算机学院"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(0))
				.andExpect(jsonPath("$.msg").value("保存失败"));
	}

	@Test
	void academyListReturnsKeyLabelOptions() throws Exception {
		when(collegeService.list()).thenReturn(List.of(sampleCollege()));

		mockMvc.perform(get("/college/academyList"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(20000))
				.andExpect(jsonPath("$.data[0].key").value("001"))
				.andExpect(jsonPath("$.data[0].label").value("计算机学院"));
	}
}
