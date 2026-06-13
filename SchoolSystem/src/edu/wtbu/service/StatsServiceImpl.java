package edu.wtbu.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import edu.wtbu.dao.StatsDao;
import edu.wtbu.pojo.Result;

@Service
public class StatsServiceImpl implements StatsService {

	@Resource
	private StatsDao statsDao;

	@Override
	public Result studentGradeStats(String studentNo) {
		try {
			if (studentNo == null || studentNo.trim().isEmpty()) {
				return new Result("fail", "学号不能为空");
			}
			boolean exists = statsDao.checkStudentExists(studentNo);
			if (!exists) {
				return new Result("fail", "学号不存在");
			}
			List<HashMap<String, Object>> gradeList = statsDao.getStudentGrades(studentNo);
			if (gradeList == null || gradeList.isEmpty()) {
				return new Result("fail", "该学生暂无成绩记录");
			}
			double sum = 0;
			double max = Double.MIN_VALUE;
			double min = Double.MAX_VALUE;
			double totalCredit = 0;
			int validCount = 0;
			for (HashMap<String, Object> grade : gradeList) {
				Object scoreObj = grade.get("score");
				if (scoreObj == null) continue;
				double score = Double.parseDouble(scoreObj.toString());
				sum += score;
				validCount++;
				if (score > max) {
					max = score;
				}
				if (score < min) {
					min = score;
				}
				if (score >= 60) {
					Object creditObj = grade.get("credit");
					if (creditObj != null) {
						totalCredit += Double.parseDouble(creditObj.toString());
					}
				}
			}
			if (validCount == 0) {
				return new Result("fail", "该学生暂无有效成绩记录");
			}
			double avg = sum / validCount;
			HashMap<String, Object> stats = new HashMap<String, Object>();
			stats.put("avgScore", Math.round(avg * 10) / 10.0);
			stats.put("maxScore", max);
			stats.put("minScore", min);
			stats.put("totalCredit", totalCredit);
			HashMap<String, Object> data = new HashMap<String, Object>();
			data.put("gradeList", gradeList);
			data.put("stats", stats);
			return new Result("success", data);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@Override
	public Result classGradeStats(String className) {
		try {
			List<HashMap<String, Object>> gradeList = statsDao.getClassGradesByName(className);
			if (gradeList == null || gradeList.isEmpty()) {
				return new Result("fail", "未找到匹配的班级或该班级暂无成绩记录");
			}
			String matchedClassName = gradeList.get(0).get("ClassName") != null ? gradeList.get(0).get("ClassName").toString() : className;
			HashMap<String, Object> data = new HashMap<String, Object>();
			data.put("className", matchedClassName);
			HashMap<String, List<HashMap<String, Object>>> courseMap = new HashMap<String, List<HashMap<String, Object>>>();
			for (HashMap<String, Object> grade : gradeList) {
				String courseNo = grade.get("CourseNo") != null ? grade.get("CourseNo").toString() : "";
				if (!courseMap.containsKey(courseNo)) {
					courseMap.put(courseNo, new ArrayList<HashMap<String, Object>>());
				}
				courseMap.get(courseNo).add(grade);
			}
			List<HashMap<String, Object>> courseStatsList = new ArrayList<HashMap<String, Object>>();
			for (String courseNo : courseMap.keySet()) {
				List<HashMap<String, Object>> courseGrades = courseMap.get(courseNo);
				Object courseNameObj = courseGrades.get(0).get("CourseName");
				String courseName = courseNameObj != null ? courseNameObj.toString() : "--";
				double sum = 0;
				double max = Double.MIN_VALUE;
				double min = Double.MAX_VALUE;
				int passCount = 0;
				int validCount = 0;
				for (HashMap<String, Object> grade : courseGrades) {
					Object scoreObj = grade.get("score");
					if (scoreObj == null) continue;
					double score = Double.parseDouble(scoreObj.toString());
					sum += score;
					validCount++;
					if (score > max) {
						max = score;
					}
					if (score < min) {
						min = score;
					}
					if (score >= 60) {
						passCount++;
					}
				}
				if (validCount == 0) continue;
				double avg = sum / validCount;
				double passRate = (double) passCount / validCount * 100;
				HashMap<String, Object> courseStats = new HashMap<String, Object>();
				courseStats.put("courseNo", courseNo);
				courseStats.put("courseName", courseName);
				courseStats.put("avgScore", Math.round(avg * 10) / 10.0);
				courseStats.put("maxScore", max);
				courseStats.put("minScore", min);
				courseStats.put("passRate", Math.round(passRate * 10) / 10.0);
				courseStatsList.add(courseStats);
			}
			data.put("courseStats", courseStatsList);
			return new Result("success", data);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}
}
