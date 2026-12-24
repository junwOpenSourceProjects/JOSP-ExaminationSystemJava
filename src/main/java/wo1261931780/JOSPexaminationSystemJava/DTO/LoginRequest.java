package wo1261931780.JOSPexaminationSystemJava.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 登录请求参数
 *
 * @author liujiajun_junw
 */
@Schema(description = "登录请求参数")
@Data
public class LoginRequest {

	@Schema(description = "用户名")
	@NotBlank(message = "用户名不能为空")
	@Size(max = 50, message = "用户名长度不能超过50")
	private String username;

	@Schema(description = "密码")
	@NotBlank(message = "密码不能为空")
	@Size(max = 100, message = "密码长度不能超过100")
	private String password;
}
