package edu.wtbu.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import edu.wtbu.dao.CourseSelectionDao;
import edu.wtbu.pojo.Page;
import edu.wtbu.pojo.Result;

@Service
public class CourseSelectionServiceImpl implements CourseSelectionService {

	@Resource
	private CourseSelectionDao courseSelectionDao;

	@Override
	public Result selectCourse(Map<String, Object> params) {
		try {
			String studentNo = (String) params.get("StudentNo");
			String courseNo = (String) params.get("CourseNo");

			if (studentNo == null || studentNo.isEmpty()) {
				return new Result("fail", "学号不能为空");
			}
			if (courseNo == null || courseNo.isEmpty()) {
				return new Result("fail", "课程编号不能为空");
			}

			if (!courseSelectionDao.checkStudentExists(studentNo)) {
				return new Result("fail", "学号不存在");
			}

			if (!courseSelectionDao.checkCourseExists(courseNo)) {
				return new Result("fail", "课程编号不存在");
			}

			if (courseSelectionDao.checkSelectionExists(studentNo, courseNo)) {
				return new Result("fail", "该学生已选择此课程，不可重复选课");
			}

			HashMap<String, Object> paramMap = new HashMap<String, Object>();
			paramMap.put("StudentNo", studentNo);
			paramMap.put("CourseNo", courseNo);
			paramMap.put("status", 0);

			int rows = courseSelectionDao.addSelection(paramMap);
			if (rows > 0) {
				return new Result("success", "选课成功");
			} else {
				return new Result("fail", "选课失败");
			}
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@Override
	public Result cancelSelection(int id) {
		try {
			HashMap<String, Object> selection = courseSelectionDao.getSelectionById(id);
			if (selection == null) {
				return new Result("fail", "选课记录不存在");
			}

			int rows = courseSelectionDao.updateSelectionStatus(id, 0);
			if (rows > 0) {
				return new Result("success", "取消选课成功");
			} else {
				return new Result("fail", "取消选课失败");
			}
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@Override
	public Result registerSelection(int id) {
		try {
			HashMap<String, Object> selection = courseSelectionDao.getSelectionById(id);
			if (selection == null) {
				return new Result("fail", "选课记录不存在");
			}

			int rows = courseSelectionDao.updateSelectionStatus(id, 1);
			if (rows > 0) {
				return new Result("success", "注册成功");
			} else {
				return new Result("fail", "注册失败");
			}
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@Override
	public Result findSelection(Map<String, Object> params, int startPage, int pageSize) {
		try {
			int total = courseSelectionDao.countSelection(params);
			int offset = (startPage - 1) * pageSize;
			List<HashMap<String, Object>> list = courseSelectionDao.findSelection(params, offset, pageSize);
			Page page = new Page(total, startPage, pageSize);
			HashMap<String, Object> data = new HashMap<String, Object>();
			data.put("page", page);
			data.put("list", list);
			return new Result("success", data);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}
}
