package edu.wtbu.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import edu.wtbu.dao.ClassDao;
import edu.wtbu.pojo.Page;
import edu.wtbu.pojo.Result;

@Service
public class ClassServiceImpl implements ClassService {

	@Resource
	private ClassDao classDao;

	@Override
	public Result addClass(Map<String, Object> params) {
		String className = (String) params.get("ClassName");
		String college = (String) params.get("college");
		String department = (String) params.get("department");
		Object studentCountObj = params.get("StudentCount");

		if (className == null || className.isEmpty()) {
			return new Result("fail", "班级名称不能为空");
		}
		if (college == null || college.isEmpty()) {
			return new Result("fail", "学院不能为空");
		}
		if (department == null || department.isEmpty()) {
			return new Result("fail", "系别不能为空");
		}
		if (studentCountObj == null) {
			return new Result("fail", "学生人数不能为空");
		}

		int studentCount = Integer.parseInt(studentCountObj.toString());
		if (studentCount <= 0) {
			return new Result("fail", "学生人数必须大于0");
		}

		boolean exists = classDao.checkClassNameExists(className, null);
		if (exists) {
			return new Result("fail", "班级名称已存在");
		}

		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("ClassName", className);
		map.put("college", college);
		map.put("department", department);
		map.put("StudentCount", studentCount);

		int rows = classDao.addClass(map);
		if (rows > 0) {
			return new Result("success", "添加成功");
		}
		return new Result("fail", "添加失败");
	}

	@Override
	public Result findClass(Map<String, Object> params, int startPage, int pageSize) {
		int total = classDao.countClass(params);
		int offset = (startPage - 1) * pageSize;
		List<HashMap<String, Object>> list = classDao.findClass(params, offset, pageSize);
		Page page = new Page(total, startPage, pageSize);
		HashMap<String, Object> data = new HashMap<String, Object>();
		data.put("page", page);
		data.put("list", list);
		return new Result("success", data);
	}

	@Override
	public Result findAllClass() {
		try {
			List<HashMap<String, Object>> list = classDao.findAllClass();
			return new Result("success", list);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@Override
	public Result updateClass(Map<String, Object> params) {
		Object idObj = params.get("id");
		if (idObj == null) {
			return new Result("fail", "班级ID不能为空");
		}

		int id = Integer.parseInt(idObj.toString());
		HashMap<String, Object> existing = classDao.getClassById(id);
		if (existing == null) {
			return new Result("fail", "班级不存在");
		}

		String className = (String) params.get("ClassName");
		if (className != null && !className.isEmpty()) {
			boolean exists = classDao.checkClassNameExists(className, id);
			if (exists) {
				return new Result("fail", "班级名称已存在");
			}
		}

		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("id", id);
		if (className != null && !className.isEmpty()) {
			map.put("ClassName", className);
		}
		String college = (String) params.get("college");
		if (college != null && !college.isEmpty()) {
			map.put("college", college);
		}
		String department = (String) params.get("department");
		if (department != null && !department.isEmpty()) {
			map.put("department", department);
		}
		Object studentCountObj = params.get("StudentCount");
		if (studentCountObj != null && !studentCountObj.toString().isEmpty()) {
			map.put("StudentCount", Integer.parseInt(studentCountObj.toString()));
		}

		int rows = classDao.updateClass(map);
		if (rows > 0) {
			return new Result("success", "更新成功");
		}
		return new Result("fail", "更新失败");
	}

	@Override
	public Result deleteClass(int id) {
		HashMap<String, Object> existing = classDao.getClassById(id);
		if (existing == null) {
			return new Result("fail", "班级不存在");
		}

		boolean hasStudents = classDao.checkStudentExists(id);
		if (hasStudents) {
			return new Result("fail", "该班级下存在关联学生，不可删除");
		}

		int rows = classDao.deleteClass(id);
		if (rows > 0) {
			return new Result("success", "删除成功");
		}
		return new Result("fail", "删除失败");
	}
}
