package wo1261931780.JOSPexaminationSystemJava.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import wo1261931780.JOSPexaminationSystemJava.DAO.ReviewListMapper;
import wo1261931780.JOSPexaminationSystemJava.entity.ReviewList;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewListServiceTest {

	@Mock
	private ReviewListMapper reviewListMapper;

	private ReviewListService reviewListServiceUnderTest;

	@BeforeEach
	void setUp() {
		reviewListServiceUnderTest = new ReviewListService();
		ReflectionTestUtils.setField(reviewListServiceUnderTest, "baseMapper", reviewListMapper);
	}

	@Test
	void insertOrUpdateSelectiveReturnsAffectedRows() {
		ReviewList record = new ReviewList();
		record.setStudentName("张三");
		when(reviewListMapper.insertOrUpdateSelective(record)).thenReturn(1);

		assertThat(reviewListServiceUnderTest.insertOrUpdateSelective(record)).isEqualTo(1);
		verify(reviewListMapper).insertOrUpdateSelective(record);
	}

	@Test
	void updateBatchReturnsAffectedRows() {
		List<ReviewList> list = List.of(new ReviewList());
		when(reviewListMapper.updateBatch(list)).thenReturn(2);

		assertThat(reviewListServiceUnderTest.updateBatch(list)).isEqualTo(2);
	}
}
