package edu.wtbu.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import edu.wtbu.dao.CourseDao;
import edu.wtbu.pojo.Page;
import edu.wtbu.pojo.Result;

@Service
public class CourseServiceImpl implements CourseService {

	@Resource
	private CourseDao courseDao;

	@Override
	public Result addCourse(Map<String, Object> params) {
		try {
			String courseNo = (String) params.get("CourseNo");
			String courseName = (String) params.get("CourseName");
			String creditStr = params.get("credit") != null ? params.get("credit").toString() : null;
			String teacherNo = (String) params.get("TeacherNo");

			if (courseNo == null || courseNo.isEmpty()) {
				return new Result("fail", "课程编号不能为空");
			}
			if (courseName == null || courseName.isEmpty()) {
				return new Result("fail", "课程名称不能为空");
			}
			if (creditStr == null || creditStr.isEmpty()) {
				return new Result("fail", "学分不能为空");
			}
			if (teacherNo == null || teacherNo.isEmpty()) {
				return new Result("fail", "教师编号不能为空");
			}

			if (!courseNo.matches("^\\d{5}$")) {
				return new Result("fail", "课程编号格式错误，必须为5位数字");
			}

			if (courseDao.checkCourseNoExists(courseNo)) {
				return new Result("fail", "课程编号已存在");
			}

			if (!courseDao.checkTeacherExists(teacherNo)) {
				return new Result("fail", "教师编号不存在");
			}

			double credit = Double.parseDouble(creditStr);
			if (credit < 0.5 || credit > 10.0) {
				return new Result("fail", "学分范围应在0.5-10.0之间");
			}

			HashMap<String, Object> paramMap = new HashMap<String, Object>();
			paramMap.put("CourseNo", courseNo);
			paramMap.put("CourseName", courseName);
			paramMap.put("credit", credit);
			paramMap.put("TeacherNo", teacherNo);

			int rows = courseDao.addCourse(paramMap);
			if (rows > 0) {
				return new Result("success", "添加课程成功");
			} else {
				return new Result("fail", "添加课程失败");
			}
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@Override
	public Result findCourse(Map<String, Object> params, int startPage, int pageSize) {
		try {
			int total = courseDao.countCourse(params);
			int offset = (startPage - 1) * pageSize;
			List<HashMap<String, Object>> list = courseDao.findCourse(params, offset, pageSize);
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
	public Result updateCourse(Map<String, Object> params) {
		try {
			String courseNo = (String) params.get("CourseNo");
			if (courseNo == null || courseNo.isEmpty()) {
				return new Result("fail", "课程编号不能为空");
			}

			HashMap<String, Object> existing = courseDao.getCourseByNo(courseNo);
			if (existing == null) {
				return new Result("fail", "课程不存在");
			}

			HashMap<String, Object> paramMap = new HashMap<String, Object>();
			paramMap.put("CourseNo", courseNo);

			if (params.get("CourseName") != null && !params.get("CourseName").toString().isEmpty()) {
				paramMap.put("CourseName", params.get("CourseName"));
			}
			if (params.get("credit") != null && !params.get("credit").toString().isEmpty()) {
				double credit = Double.parseDouble(params.get("credit").toString());
				if (credit < 0.5 || credit > 10.0) {
					return new Result("fail", "学分范围应在0.5-10.0之间");
				}
				paramMap.put("credit", credit);
			}
			if (params.get("TeacherNo") != null && !params.get("TeacherNo").toString().isEmpty()) {
				String teacherNo = params.get("TeacherNo").toString();
				if (!courseDao.checkTeacherExists(teacherNo)) {
					return new Result("fail", "教师编号不存在");
				}
				paramMap.put("TeacherNo", teacherNo);
			}

			int rows = courseDao.updateCourse(paramMap);
			if (rows > 0) {
				return new Result("success", "更新课程成功");
			} else {
				return new Result("fail", "更新课程失败");
			}
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@Override
	public Result deleteCourse(String courseNo) {
		try {
			if (courseNo == null || courseNo.isEmpty()) {
				return new Result("fail", "课程编号不能为空");
			}

			HashMap<String, Object> existing = courseDao.getCourseByNo(courseNo);
			if (existing == null) {
				return new Result("fail", "课程不存在");
			}

			if (courseDao.checkSelectionExists(courseNo)) {
				return new Result("fail", "该课程存在关联选课记录，不可删除");
			}

			if (courseDao.checkGradeExists(courseNo)) {
				return new Result("fail", "该课程存在关联成绩记录，不可删除");
			}

			int rows = courseDao.deleteCourse(courseNo);
			if (rows > 0) {
				return new Result("success", "删除课程成功");
			} else {
				return new Result("fail", "删除课程失败");
			}
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}
}
