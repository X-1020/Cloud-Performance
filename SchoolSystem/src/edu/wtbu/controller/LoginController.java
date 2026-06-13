package edu.wtbu.controller;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import edu.wtbu.pojo.Result;
import edu.wtbu.service.UserService;

@Controller
@RequestMapping("/")
public class LoginController {

	@Resource
	private UserService userService;

	@RequestMapping("/dologin")
	@ResponseBody
	public Result login(String role, String userNo, String password) {
		try {
			return userService.login(role, userNo, password);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}
}
