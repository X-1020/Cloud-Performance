package edu.wtbu.service;

import java.util.HashMap;
import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import edu.wtbu.dao.UserDao;
import edu.wtbu.pojo.Result;

@Service
public class UserServiceImpl implements UserService {

	@Resource
	private UserDao userDao;

	@Override
	public Result login(String role, String userNo, String password) {
		if (role == null || (!role.equals("teacher") && !role.equals("student"))) {
			return new Result("fail", "角色参数错误");
		}
		if (userNo == null || userNo.trim().isEmpty()) {
			return new Result("fail", "工号/学号不能为空");
		}
		if (password == null || password.trim().isEmpty()) {
			return new Result("fail", "密码不能为空");
		}
		if (role.equals("teacher")) {
			boolean exists = userDao.teacherExists(userNo);
			if (!exists) {
				return new Result("fail", "教师账号不存在");
			}
			List<HashMap<String, Object>> list = userDao.teacherLogin(userNo, password);
			if (list == null || list.isEmpty()) {
				return new Result("fail", "密码错误");
			}
			HashMap<String, Object> userInfo = list.get(0);
			HashMap<String, Object> data = new HashMap<String, Object>();
			data.put("role", "teacher");
			data.put("userInfo", userInfo);
			return new Result("success", data);
		} else {
			boolean exists = userDao.studentExists(userNo);
			if (!exists) {
				return new Result("fail", "学生账号不存在");
			}
			List<HashMap<String, Object>> list = userDao.studentLogin(userNo, password);
			if (list == null || list.isEmpty()) {
				return new Result("fail", "密码错误");
			}
			HashMap<String, Object> userInfo = list.get(0);
			HashMap<String, Object> data = new HashMap<String, Object>();
			data.put("role", "student");
			data.put("userInfo", userInfo);
			return new Result("success", data);
		}
	}
}
