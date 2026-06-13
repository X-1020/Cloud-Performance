package edu.wtbu.controller;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import edu.wtbu.pojo.Result;
import edu.wtbu.service.StatsService;

@Controller
@RequestMapping("/")
public class StatsController {

	@Resource
	private StatsService statsService;

	@RequestMapping(value = "/studentGradeStats", method = RequestMethod.GET)
	@ResponseBody
	public Result studentGradeStats(String studentNo) {
		return statsService.studentGradeStats(studentNo);
	}

	@RequestMapping(value = "/classGradeStats", method = RequestMethod.GET)
	@ResponseBody
	public Result classGradeStats(String className) {
		if (className == null || className.trim().isEmpty()) {
			return new Result("fail", "班级名称不能为空");
		}
		return statsService.classGradeStats(className.trim());
	}
}
