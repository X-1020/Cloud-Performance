package edu.wtbu.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import edu.wtbu.dao.GradeDao;
import edu.wtbu.pojo.Page;
import edu.wtbu.pojo.Result;

@Service
public class GradeServiceImpl implements GradeService {

	@Resource
	private GradeDao gradeDao;

	@Override
	public Result addGrade(Map<String, Object> params) {
		try {
			String studentNo = (String) params.get("StudentNo");
			String courseNo = (String) params.get("CourseNo");
			String scoreStr = params.get("score") != null ? params.get("score").toString() : null;
			String examTime = (String) params.get("ExamTime");
			if (examTime != null && examTime.contains("T")) {
				examTime = examTime.replace("T", " ");
			}
			String examPlace = (String) params.get("ExamPlace");

			if (studentNo == null || studentNo.isEmpty()) {
				return new Result("fail", "学号不能为空");
			}
			if (courseNo == null || courseNo.isEmpty()) {
				return new Result("fail", "课程编号不能为空");
			}
			if (scoreStr == null || scoreStr.isEmpty()) {
				return new Result("fail", "成绩不能为空");
			}
			if (examTime == null || examTime.isEmpty()) {
				return new Result("fail", "考试时间不能为空");
			}
			if (examPlace == null || examPlace.isEmpty()) {
				return new Result("fail", "考试地点不能为空");
			}

			if (!gradeDao.checkStudentExists(studentNo)) {
				return new Result("fail", "学号不存在");
			}

			if (!gradeDao.checkCourseExists(courseNo)) {
				return new Result("fail", "课程编号不存在");
			}

			int status = gradeDao.checkSelectionStatus(studentNo, courseNo);
			if (status == 0) {
				return new Result("fail", "该学生未选此课程，无法录入成绩");
			}
			if (status != 1) {
				return new Result("fail", "该学生此课程未注册，无法录入成绩");
			}

			double score = Double.parseDouble(scoreStr);
			if (score < 0 || score > 100) {
				return new Result("fail", "成绩范围应在0-100之间");
			}

			if (gradeDao.checkGradeExists(studentNo, courseNo)) {
				return new Result("fail", "该学生此课程成绩已录入");
			}

			HashMap<String, Object> paramMap = new HashMap<String, Object>();
			paramMap.put("StudentNo", studentNo);
			paramMap.put("CourseNo", courseNo);
			paramMap.put("score", score);
			paramMap.put("ExamTime", examTime);
			paramMap.put("ExamPlace", examPlace);

			int rows = gradeDao.addGrade(paramMap);
			if (rows > 0) {
				return new Result("success", "添加成绩成功");
			} else {
				return new Result("fail", "添加成绩失败");
			}
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@Override
	public Result findGrade(Map<String, Object> params, int startPage, int pageSize) {
		try {
			int total = gradeDao.countGrade(params);
			int offset = (startPage - 1) * pageSize;
			List<HashMap<String, Object>> list = gradeDao.findGrade(params, offset, pageSize);
			Page page = new Page(total, startPage, pageSize);
			HashMap<String, Object> data = new HashMap<String, Object>();
			data.put("page", page);
			data.put("list", list);
			return new Result("success", data);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@Override
	public Result updateGrade(Map<String, Object> params) {
		try {
			String idStr = params.get("id") != null ? params.get("id").toString() : null;
			String scoreStr = params.get("score") != null ? params.get("score").toString() : null;

			if (idStr == null || idStr.isEmpty()) {
				return new Result("fail", "成绩记录ID不能为空");
			}
			if (scoreStr == null || scoreStr.isEmpty()) {
				return new Result("fail", "成绩不能为空");
			}

			int id = Integer.parseInt(idStr);
			HashMap<String, Object> existing = gradeDao.getGradeById(id);
			if (existing == null) {
				return new Result("fail", "成绩记录不存在");
			}

			double score = Double.parseDouble(scoreStr);
			if (score < 0 || score > 100) {
				return new Result("fail", "成绩范围应在0-100之间");
			}

			HashMap<String, Object> paramMap = new HashMap<String, Object>();
			paramMap.put("id", id);
			paramMap.put("score", score);

			int rows = gradeDao.updateGrade(paramMap);
			if (rows > 0) {
				return new Result("success", "更新成绩成功");
			} else {
				return new Result("fail", "更新成绩失败");
			}
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}
}
