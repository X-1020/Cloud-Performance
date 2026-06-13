package edu.wtbu.controller;

import java.util.HashMap;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import edu.wtbu.pojo.Result;
import edu.wtbu.service.StudentService;

@Controller
@RequestMapping("/")
public class StudentController {

	@Resource
	private StudentService studentService;

	@RequestMapping(value = "/addStudent", method = RequestMethod.POST)
	@ResponseBody
	public Result addStudent(String StudentNo, String name, Integer gender, String BirthDate, String EnrollDate, String phone, Integer ClassId) {
		HashMap<String, Object> params = new HashMap<String, Object>();
		params.put("StudentNo", StudentNo);
		params.put("name", name);
		params.put("gender", gender);
		params.put("BirthDate", BirthDate);
		params.put("EnrollDate", EnrollDate);
		params.put("phone", phone);
		params.put("ClassId", ClassId);
		return studentService.addStudent(params);
	}

	@RequestMapping(value = "/findStudent", method = RequestMethod.GET)
	@ResponseBody
	public Result findStudent(String name, Integer classId, Integer startPage, Integer pageSize) {
		if (startPage == null || startPage < 1) {
			startPage = 1;
		}
		if (pageSize == null || pageSize < 1) {
			pageSize = 10;
		}
		HashMap<String, Object> params = new HashMap<String, Object>();
		params.put("name", name);
		params.put("classId", classId);
		return studentService.findStudent(params, startPage, pageSize);
	}

	@RequestMapping(value = "/updateStudent", method = RequestMethod.POST)
	@ResponseBody
	public Result updateStudent(Integer id, String StudentNo, String name, Integer gender, String BirthDate, String EnrollDate, String phone, Integer ClassId) {
		HashMap<String, Object> params = new HashMap<String, Object>();
		params.put("id", id);
		params.put("StudentNo", StudentNo);
		params.put("name", name);
		params.put("gender", gender);
		params.put("BirthDate", BirthDate);
		params.put("EnrollDate", EnrollDate);
		params.put("phone", phone);
		params.put("ClassId", ClassId);
		return studentService.updateStudent(params);
	}

	@RequestMapping(value = "/deleteStudent", method = RequestMethod.POST)
	@ResponseBody
	public Result deleteStudent(Integer id) {
		if (id == null) {
			return new Result("fail", "学生ID不能为空");
		}
		return studentService.deleteStudent(id);
	}

	@RequestMapping(value = "/getStudentInfo", method = RequestMethod.GET)
	@ResponseBody
	public Result getStudentInfo(String studentNo) {
		return studentService.getStudentInfo(studentNo);
	}
}
