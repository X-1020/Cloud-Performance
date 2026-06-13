package edu.wtbu.controller;

import java.util.HashMap;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import edu.wtbu.pojo.Result;
import edu.wtbu.service.GradeService;

@Controller
@RequestMapping("/")
public class GradeController {

	@Resource
	private GradeService gradeService;

	@RequestMapping(value = "addGrade", method = RequestMethod.POST)
	@ResponseBody
	public Result addGrade(@RequestParam HashMap<String, Object> params) {
		try {
			return gradeService.addGrade(params);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@RequestMapping(value = "findGrade", method = RequestMethod.GET)
	@ResponseBody
	public Result findGrade(@RequestParam(required = false) String studentNo,
			@RequestParam(required = false) String studentName,
			@RequestParam(required = false) String courseName,
			@RequestParam(required = false) String className,
			@RequestParam(defaultValue = "1") int startPage,
			@RequestParam(defaultValue = "10") int pageSize) {
		try {
			HashMap<String, Object> params = new HashMap<String, Object>();
			if (studentNo != null && !studentNo.isEmpty()) {
				params.put("studentNo", studentNo);
			}
			if (studentName != null && !studentName.isEmpty()) {
				params.put("studentName", studentName);
			}
			if (courseName != null && !courseName.isEmpty()) {
				params.put("courseName", courseName);
			}
			if (className != null && !className.isEmpty()) {
				params.put("className", className);
			}
			return gradeService.findGrade(params, startPage, pageSize);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@RequestMapping(value = "updateGrade", method = RequestMethod.POST)
	@ResponseBody
	public Result updateGrade(@RequestParam HashMap<String, Object> params) {
		try {
			return gradeService.updateGrade(params);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}
}
