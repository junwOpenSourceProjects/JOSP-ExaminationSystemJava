package wo1261931780.JOSPexaminationSystemJava.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import wo1261931780.JOSPexaminationSystemJava.DAO.CollegeMapper;
import wo1261931780.JOSPexaminationSystemJava.entity.College;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CollegeServiceTest {

	@Mock
	private CollegeMapper collegeMapper;

	private CollegeService collegeServiceUnderTest;

	@BeforeEach
	void setUp() {
		collegeServiceUnderTest = new CollegeService();
		ReflectionTestUtils.setField(collegeServiceUnderTest, "baseMapper", collegeMapper);
	}

	private College sampleCollege() {
		College college = new College();
		college.setId("1");
		college.setAcademyCode("001");
		college.setAcademyName("计算机学院");
		return college;
	}

	@Test
	void insertOrUpdateReturnsTrueWhenMapperSucceeds() {
		College college = sampleCollege();
		when(collegeMapper.insertOrUpdate(college)).thenReturn(true);

		assertThat(collegeServiceUnderTest.insertOrUpdate(college)).isTrue();
		verify(collegeMapper).insertOrUpdate(college);
	}

	@Test
	void insertOrUpdateReturnsFalseWhenMapperFails() {
		College college = sampleCollege();
		when(collegeMapper.insertOrUpdate(college)).thenReturn(false);

		assertThat(collegeServiceUnderTest.insertOrUpdate(college)).isFalse();
	}

	@Test
	void batchInsertReturnsAffectedRows() {
		List<College> list = List.of(sampleCollege());
		when(collegeMapper.batchInsert(list)).thenReturn(1);

		assertThat(collegeServiceUnderTest.batchInsert(list)).isEqualTo(1);
	}
}
