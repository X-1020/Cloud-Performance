package edu.wtbu.controller;

import java.util.HashMap;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import edu.wtbu.pojo.Result;
import edu.wtbu.service.ClassService;

@Controller
@RequestMapping("/")
public class ClassController {

	@Resource
	private ClassService classService;

	@RequestMapping("addClass")
	@ResponseBody
	public Result addClass(@RequestParam HashMap<String, Object> params) {
		try {
			return classService.addClass(params);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@RequestMapping("findClass")
	@ResponseBody
	public Result findClass(@RequestParam(required = false) String college,
			@RequestParam(defaultValue = "1") int startPage,
			@RequestParam(defaultValue = "10") int pageSize) {
		try {
			HashMap<String, Object> params = new HashMap<String, Object>();
			if (college != null && !college.isEmpty()) {
				params.put("college", college);
			}
			return classService.findClass(params, startPage, pageSize);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@RequestMapping("findAllClass")
	@ResponseBody
	public Result findAllClass() {
		try {
			return classService.findAllClass();
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@RequestMapping("updateClass")
	@ResponseBody
	public Result updateClass(@RequestParam HashMap<String, Object> params) {
		try {
			return classService.updateClass(params);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@RequestMapping("deleteClass")
	@ResponseBody
	public Result deleteClass(@RequestParam int id) {
		try {
			return classService.deleteClass(id);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}
}
