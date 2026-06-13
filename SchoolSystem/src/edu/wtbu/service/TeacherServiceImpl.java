package edu.wtbu.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import edu.wtbu.dao.TeacherDao;
import edu.wtbu.pojo.Page;
import edu.wtbu.pojo.Result;

@Service
public class TeacherServiceImpl implements TeacherService {

	@Resource
	private TeacherDao teacherDao;

	@Override
	public Result addTeacher(Map<String, Object> params) {
		try {
			String teacher_no = (String) params.get("TeacherNo");
			String name = (String) params.get("name");
			Object genderObj = params.get("gender");
			String department = (String) params.get("department");
			String phone = (String) params.get("phone");
			String entry_date = (String) params.get("EntryDate");

			if (teacher_no == null || teacher_no.trim().isEmpty()) {
				return new Result("fail", "工号不能为空");
			}
			if (name == null || name.trim().isEmpty()) {
				return new Result("fail", "姓名不能为空");
			}
			if (genderObj == null) {
				return new Result("fail", "性别不能为空");
			}
			if (department == null || department.trim().isEmpty()) {
				return new Result("fail", "院系不能为空");
			}
			if (phone == null || phone.trim().isEmpty()) {
				return new Result("fail", "联系电话不能为空");
			}
			if (entry_date == null || entry_date.trim().isEmpty()) {
				return new Result("fail", "入职日期不能为空");
			}

			if (!teacher_no.matches("^t\\d{9}$")) {
				return new Result("fail", "工号格式不正确，应为t+年份+6位数字，共10位");
			}

			boolean exists = teacherDao.checkTeacherNoExists(teacher_no, null);
			if (exists) {
				return new Result("fail", "工号已存在");
			}

			HashMap<String, Object> map = new HashMap<String, Object>();
			map.put("TeacherNo", teacher_no);
			map.put("name", name);
			map.put("gender", genderObj);
			map.put("department", department);
			map.put("phone", phone);
			map.put("EntryDate", entry_date);
			map.put("Password", "123123");

			int rows = teacherDao.addTeacher(map);
			if (rows > 0) {
				return new Result("success", "添加成功");
			} else {
				return new Result("fail", "添加失败");
			}
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@Override
	public Result findTeacher(Map<String, Object> params, int startPage, int pageSize) {
		try {
			HashMap<String, Object> queryMap = new HashMap<String, Object>();
			String department = (String) params.get("department");
			if (department != null && !department.trim().isEmpty()) {
				queryMap.put("department", department);
			}

			int total = teacherDao.countTeacher(queryMap);
			int offset = (startPage - 1) * pageSize;
			List<HashMap<String, Object>> list = teacherDao.findTeacher(queryMap, offset, pageSize);

			Page page = new Page(total, startPage, pageSize);
			HashMap<String, Object> data = new HashMap<String, Object>();
			data.put("list", list);
			data.put("page", page);

			return new Result("success", data);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@Override
	public Result updateTeacher(Map<String, Object> params) {
		try {
			Object idObj = params.get("id");
			if (idObj == null) {
				return new Result("fail", "教师ID不能为空");
			}
			int id = Integer.parseInt(idObj.toString());

			HashMap<String, Object> teacher = teacherDao.getTeacherById(id);
			if (teacher == null) {
				return new Result("fail", "教师不存在");
			}

			HashMap<String, Object> map = new HashMap<String, Object>();
			map.put("id", id);

			String name = (String) params.get("name");
			if (name != null && !name.trim().isEmpty()) {
				map.put("name", name);
			}

			Object genderObj = params.get("gender");
			if (genderObj != null) {
				map.put("gender", genderObj);
			}

			String department = (String) params.get("department");
			if (department != null && !department.trim().isEmpty()) {
				map.put("department", department);
			}

			String phone = (String) params.get("phone");
			if (phone != null && !phone.trim().isEmpty()) {
				map.put("phone", phone);
			}

			String entry_date = (String) params.get("EntryDate");
			if (entry_date != null && !entry_date.trim().isEmpty()) {
				map.put("EntryDate", entry_date);
			}

			int rows = teacherDao.updateTeacher(map);
			if (rows > 0) {
				return new Result("success", "更新成功");
			} else {
				return new Result("fail", "更新失败");
			}
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@Override
	public Result deleteTeacher(int id) {
		try {
			HashMap<String, Object> teacher = teacherDao.getTeacherById(id);
			if (teacher == null) {
				return new Result("fail", "教师不存在");
			}

			boolean hasCourse = teacherDao.checkCourseExists(id);
			if (hasCourse) {
				return new Result("fail", "该教师有关联课程，不可删除");
			}

			int rows = teacherDao.deleteTeacher(id);
			if (rows > 0) {
				return new Result("success", "删除成功");
			} else {
				return new Result("fail", "删除失败");
			}
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}
}
