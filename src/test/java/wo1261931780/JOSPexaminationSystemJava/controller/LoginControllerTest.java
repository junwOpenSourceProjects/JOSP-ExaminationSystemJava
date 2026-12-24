package wo1261931780.JOSPexaminationSystemJava.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import wo1261931780.JOSPexaminationSystemJava.entity.LoginUser;
import wo1261931780.JOSPexaminationSystemJava.service.LoginUserService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoginController.class)
class LoginControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private LoginUserService loginUserService;

	private LoginUser userWithPassword(String rawPassword) {
		LoginUser user = new LoginUser();
		user.setId(1L);
		user.setUsername("admin");
		user.setName("管理员");
		user.setPassword(new BCryptPasswordEncoder().encode(rawPassword));
		return user;
	}

	@Test
	void loginSuccessReturnsUserWithoutPassword() throws Exception {
		when(loginUserService.getOne(any(), eq(false))).thenReturn(userWithPassword("secret"));

		mockMvc.perform(post("/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"username\":\"admin\",\"password\":\"secret\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(20000))
				.andExpect(jsonPath("$.data.username").value("admin"))
				.andExpect(jsonPath("$.data.name").value("管理员"));
	}

	@Test
	void loginWithWrongPasswordReturnsError() throws Exception {
		when(loginUserService.getOne(any(), eq(false))).thenReturn(userWithPassword("secret"));

		mockMvc.perform(post("/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"username\":\"admin\",\"password\":\"wrong\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(0))
				.andExpect(jsonPath("$.msg").value("账号或密码错误"));
	}

	@Test
	void loginWithUnknownUserReturnsError() throws Exception {
		when(loginUserService.getOne(any(), eq(false))).thenReturn(null);

		mockMvc.perform(post("/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"username\":\"nobody\",\"password\":\"secret\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(0))
				.andExpect(jsonPath("$.msg").value("账号或密码错误"));
	}

	@Test
	void loginWithBlankUsernameFailsValidation() throws Exception {
		mockMvc.perform(post("/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"username\":\"\",\"password\":\"secret\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(0))
				.andExpect(jsonPath("$.msg").value("用户名不能为空"));
		verify(loginUserService, never()).getOne(any(), eq(false));
	}

	@Test
	void loginWithMissingPasswordFailsValidation() throws Exception {
		mockMvc.perform(post("/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"username\":\"admin\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(0))
				.andExpect(jsonPath("$.msg").value("密码不能为空"));
		verify(loginUserService, never()).getOne(any(), eq(false));
	}

	@Test
	void userInfoReturnsFixedAdminInfo() throws Exception {
		mockMvc.perform(get("/info"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(20000))
				.andExpect(jsonPath("$.data.name").value("Super Admin"))
				.andExpect(jsonPath("$.data.roles[0]").value("admin"));
	}
}
