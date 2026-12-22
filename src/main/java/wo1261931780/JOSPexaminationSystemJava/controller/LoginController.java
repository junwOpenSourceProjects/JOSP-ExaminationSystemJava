package wo1261931780.JOSPexaminationSystemJava.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import wo1261931780.JOSPexaminationSystemJava.config.ShowResult;
import wo1261931780.JOSPexaminationSystemJava.entity.AccountRole;
import wo1261931780.JOSPexaminationSystemJava.entity.LoginUser;
import wo1261931780.JOSPexaminationSystemJava.service.LoginUserService;

import java.util.ArrayList;
import java.util.List;

/**
 * Authentication endpoints using BCrypt password verification.
 */
@RestController
public class LoginController {
	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	@Autowired
	private LoginUserService loginUserService;

	@PostMapping("/login")
	public ShowResult<LoginUser> userLogin(@RequestBody LoginUser loginUser) {
		if (loginUser == null || StrUtil.isBlank(loginUser.getUsername()) || StrUtil.isBlank(loginUser.getPassword())) {
			return ShowResult.sendError("用户名或密码不能为空");
		}
		LambdaQueryWrapper<LoginUser> lambdaQueryWrapper = new LambdaQueryWrapper<>();
		lambdaQueryWrapper.eq(LoginUser::getUsername, loginUser.getUsername());
		LoginUser userServiceOne = loginUserService.getOne(lambdaQueryWrapper, false);
		if (userServiceOne == null || userServiceOne.getPassword() == null
				|| !passwordEncoder.matches(loginUser.getPassword(), userServiceOne.getPassword())) {
			return ShowResult.sendError("账号或密码错误");
		}
		userServiceOne.setPassword(null);
		return ShowResult.sendSuccess(userServiceOne);
	}

	/**
	 * 获取用户信息，暂时写死
	 * @return 用户信息
	 */
	@GetMapping("/info")
	public ShowResult<AccountRole> userInfo() {
		AccountRole accountRole = new AccountRole();
		List<String> strings = new ArrayList<>();
		strings.add("admin");
		accountRole.setRoles(strings);
		accountRole.setIntroduction("I am a super administrator");
		accountRole.setAvatar("https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif");
		accountRole.setName("Super Admin");
		return ShowResult.sendSuccess(accountRole);
	}
}
