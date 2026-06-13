package edu.wtbu.controller;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import edu.wtbu.pojo.Result;
import edu.wtbu.service.TeacherService;

@Controller
@RequestMapping("/")
public class TeacherController {

	@Resource
	private TeacherService teacherService;

	@RequestMapping(value = "addTeacher", method = RequestMethod.POST)
	@ResponseBody
	public Result addTeacher(String TeacherNo, String name, Integer gender, String department, String phone, String EntryDate) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("TeacherNo", TeacherNo);
		params.put("name", name);
		params.put("gender", gender);
		params.put("department", department);
		params.put("phone", phone);
		params.put("EntryDate", EntryDate);
		return teacherService.addTeacher(params);
	}

	@RequestMapping(value = "findTeacher", method = RequestMethod.GET)
	@ResponseBody
	public Result findTeacher(String department, Integer startPage, Integer pageSize) {
		if (startPage == null || startPage < 1) {
			startPage = 1;
		}
		if (pageSize == null || pageSize < 1) {
			pageSize = 10;
		}
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("department", department);
		return teacherService.findTeacher(params, startPage, pageSize);
	}

	@RequestMapping(value = "updateTeacher", method = RequestMethod.POST)
	@ResponseBody
	public Result updateTeacher(Integer id, String name, Integer gender, String department, String phone, String EntryDate) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("id", id);
		params.put("name", name);
		params.put("gender", gender);
		params.put("department", department);
		params.put("phone", phone);
		params.put("EntryDate", EntryDate);
		return teacherService.updateTeacher(params);
	}

	@RequestMapping(value = "deleteTeacher", method = RequestMethod.POST)
	@ResponseBody
	public Result deleteTeacher(Integer id) {
		if (id == null) {
			return new Result("fail", "教师ID不能为空");
		}
		return teacherService.deleteTeacher(id);
	}
}
