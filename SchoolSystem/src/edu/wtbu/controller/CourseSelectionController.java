package edu.wtbu.controller;

import java.util.HashMap;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import edu.wtbu.pojo.Result;
import edu.wtbu.service.CourseSelectionService;

@Controller
@RequestMapping("/")
public class CourseSelectionController {

	@Resource
	private CourseSelectionService courseSelectionService;

	@RequestMapping(value = "selectCourse", method = RequestMethod.POST)
	@ResponseBody
	public Result selectCourse(@RequestParam HashMap<String, Object> params) {
		try {
			return courseSelectionService.selectCourse(params);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@RequestMapping(value = "cancelSelection", method = RequestMethod.POST)
	@ResponseBody
	public Result cancelSelection(@RequestParam int id) {
		try {
			return courseSelectionService.cancelSelection(id);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@RequestMapping(value = "registerSelection", method = RequestMethod.POST)
	@ResponseBody
	public Result registerSelection(@RequestParam int id) {
		try {
			return courseSelectionService.registerSelection(id);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@RequestMapping(value = "findSelection", method = RequestMethod.GET)
	@ResponseBody
	public Result findSelection(@RequestParam(required = false) String studentNo,
			@RequestParam(required = false) String courseNo,
			@RequestParam(required = false) Integer status,
			@RequestParam(defaultValue = "1") int startPage,
			@RequestParam(defaultValue = "10") int pageSize) {
		try {
			HashMap<String, Object> params = new HashMap<String, Object>();
			if (studentNo != null && !studentNo.isEmpty()) {
				params.put("studentNo", studentNo);
			}
			if (courseNo != null && !courseNo.isEmpty()) {
				params.put("courseNo", courseNo);
			}
			if (status != null) {
				params.put("status", status);
			}
			return courseSelectionService.findSelection(params, startPage, pageSize);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}
}
