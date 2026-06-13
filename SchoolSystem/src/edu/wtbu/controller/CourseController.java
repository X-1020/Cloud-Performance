package edu.wtbu.controller;

import java.util.HashMap;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import edu.wtbu.pojo.Result;
import edu.wtbu.service.CourseService;

@Controller
@RequestMapping("/")
public class CourseController {

	@Resource
	private CourseService courseService;

	@RequestMapping(value = "addCourse", method = RequestMethod.POST)
	@ResponseBody
	public Result addCourse(@RequestParam HashMap<String, Object> params) {
		try {
			return courseService.addCourse(params);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@RequestMapping(value = "findCourse", method = RequestMethod.GET)
	@ResponseBody
	public Result findCourse(@RequestParam(required = false) String CourseName,
			@RequestParam(required = false) String teacherNo,
			@RequestParam(defaultValue = "1") int startPage,
			@RequestParam(defaultValue = "10") int pageSize) {
		try {
			HashMap<String, Object> params = new HashMap<String, Object>();
			if (CourseName != null && !CourseName.isEmpty()) {
				params.put("CourseName", CourseName);
			}
			if (teacherNo != null && !teacherNo.isEmpty()) {
				params.put("teacherNo", teacherNo);
			}
			return courseService.findCourse(params, startPage, pageSize);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@RequestMapping(value = "updateCourse", method = RequestMethod.POST)
	@ResponseBody
	public Result updateCourse(@RequestParam HashMap<String, Object> params) {
		try {
			return courseService.updateCourse(params);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@RequestMapping(value = "deleteCourse", method = RequestMethod.POST)
	@ResponseBody
	public Result deleteCourse(@RequestParam String CourseNo) {
		try {
			return courseService.deleteCourse(CourseNo);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}
}
