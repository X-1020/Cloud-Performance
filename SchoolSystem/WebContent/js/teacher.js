/**
 * 教师端 - 成绩管理系统
 * 依赖: js/common.js (提供 ajaxGet, ajaxPost, getQueryParam)
 */
(function () {
    'use strict';

    var userNo = getQueryParam('userNo') || '';
    var userName = getQueryParam('name') || '';
    var currentPage = getQueryParam('page') || 'courses';

    // 当前选中的课程信息（用于成绩录入）
    var currentCourse = null;

    // 学生成绩录入状态
    var studentScores = {};

    function isSuccess(res) {
        return res && res.flag === 'success';
    }

    function calcTotalPage(pageData) {
        if (!pageData) return 1;
        var total = pageData.total || 0;
        var pageSize = pageData.pageSize || 10;
        if (pageSize <= 0) return 1;
        return Math.ceil(total / pageSize) || 1;
    }

    function showToast(msg, type) {
        var toast = document.getElementById('toast');
        toast.textContent = msg;
        toast.className = 'toast ' + (type || 'success');
        void toast.offsetWidth;
        toast.classList.add('show');
        setTimeout(function () {
            toast.classList.remove('show');
        }, 2500);
    }

    function escapeHtml(str) {
        if (typeof str !== 'string') return str;
        return str.replace(/&/g, '&amp;')
                  .replace(/</g, '&lt;')
                  .replace(/>/g, '&gt;')
                  .replace(/"/g, '&quot;')
                  .replace(/'/g, '&#39;');
    }

    function formatExamTime(timeStr) {
        if (!timeStr) return '--';
        return timeStr.replace('T', ' ');
    }

    // ========== 初始化 ==========
    function init() {
        if (!userNo) {
            window.location.href = 'login.html';
            return;
        }
        document.getElementById('teacherName').textContent = userName || userNo || '--';
        document.getElementById('teacherNo').textContent = userNo || '教师';

        updateNavLinks();
        showPage(currentPage);
        bindGradeQuery();
        bindEditModal();
        bindLogout();

        if (currentPage === 'courses') {
            loadCourses(1);
        } else if (currentPage === 'input') {
            var courseNo = getQueryParam('courseNo');
            var courseName = getQueryParam('courseName');
            if (courseNo && courseName) {
                currentCourse = { CourseNo: courseNo, CourseName: courseName };
                showInputPage();
            } else {
                window.location.href = 'teacher.html?page=courses&userNo=' + encodeURIComponent(userNo) + '&name=' + encodeURIComponent(userName);
            }
        } else if (currentPage === 'query') {
            bindGradeQuery();
        }
    }

    // ========== 更新导航链接 ==========
    function updateNavLinks() {
        var navItems = document.querySelectorAll('.side-nav-item');
        navItems.forEach(function (item) {
            var page = item.getAttribute('data-page');
            item.href = 'teacher.html?page=' + page + '&userNo=' + encodeURIComponent(userNo) + '&name=' + encodeURIComponent(userName);
        });
    }

    // ========== 页面切换 ==========
    function showPage(page) {
        document.querySelectorAll('.page-content').forEach(function (p) {
            p.classList.remove('active');
        });

        document.querySelectorAll('.side-nav-item').forEach(function (n) {
            n.classList.remove('active');
        });

        var targetPage = document.getElementById(page + 'Page');
        if (targetPage) {
            targetPage.classList.add('active');
        }

        var targetNav = document.querySelector('.side-nav-item[data-page="' + page + '"]');
        if (targetNav) {
            targetNav.classList.add('active');
        }
    }

    // ========== 我的课程 ==========
    var coursesState = { startPage: 1, pageSize: 10, totalPage: 1 };

    function loadCourses(page) {
        coursesState.startPage = page || 1;

        ajaxGet(getContextPath() + '/findCourse', {
            teacherNo: userNo,
            startPage: coursesState.startPage,
            pageSize: coursesState.pageSize
        }, function (res) {
            var tbody = document.getElementById('coursesBody');
            var pagination = document.getElementById('coursesPagination');

            if (isSuccess(res)) {
                var data = res.data || {};
                var list = data.list || [];
                var pageData = data.page;
                coursesState.totalPage = calcTotalPage(pageData);

                renderCoursesTable(list);
                renderCoursesPagination();
            } else {
                tbody.innerHTML = '<tr><td colspan="5" class="empty-tip">暂无课程数据</td></tr>';
                pagination.innerHTML = '';
                showToast(res.data || '加载失败', 'error');
            }
        });
    }

    function renderCoursesTable(list) {
        var tbody = document.getElementById('coursesBody');
        if (!list || list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4" class="empty-tip">暂无课程数据</td></tr>';
            return;
        }

        var html = '';
        list.forEach(function (item) {
            html += '<tr>'
                + '<td>' + escapeHtml(item.CourseNo || item.courseNo || '--') + '</td>'
                + '<td>' + escapeHtml(item.CourseName || item.courseName || '--') + '</td>'
                + '<td>' + (item.Credit !== undefined ? item.Credit : (item.credit !== undefined ? item.credit : '--')) + '</td>'
                + '<td><button class="btn btn-primary btn-sm enter-grade-btn" data-course-no="' + escapeHtml(String(item.CourseNo || item.courseNo || '')) + '" data-course-name="' + escapeHtml(String(item.CourseName || item.courseName || '')) + '">成绩录入</button></td>'
                + '</tr>';
        });
        tbody.innerHTML = html;

        tbody.querySelectorAll('.enter-grade-btn').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var courseNo = btn.getAttribute('data-course-no');
                var courseName = btn.getAttribute('data-course-name');
                window.location.href = 'teacher.html?page=input&userNo=' + encodeURIComponent(userNo) + '&name=' + encodeURIComponent(userName) + '&courseNo=' + encodeURIComponent(courseNo) + '&courseName=' + encodeURIComponent(courseName);
            });
        });
    }

    function renderCoursesPagination() {
        var pagination = document.getElementById('coursesPagination');
        if (coursesState.totalPage <= 1) {
            pagination.innerHTML = '';
            return;
        }

        var html = '';
        html += '<button class="page-btn' + (coursesState.startPage <= 1 ? ' disabled' : '') + '" ' +
            (coursesState.startPage <= 1 ? 'disabled' : '') +
            ' data-page="' + (coursesState.startPage - 1) + '">上一页</button>';

        var start = Math.max(1, coursesState.startPage - 2);
        var end = Math.min(coursesState.totalPage, coursesState.startPage + 2);
        for (var i = start; i <= end; i++) {
            html += '<button class="page-btn' + (i === coursesState.startPage ? ' active' : '') + '" data-page="' + i + '">' + i + '</button>';
        }

        html += '<button class="page-btn' + (coursesState.startPage >= coursesState.totalPage ? ' disabled' : '') + '" ' +
            (coursesState.startPage >= coursesState.totalPage ? 'disabled' : '') +
            ' data-page="' + (coursesState.startPage + 1) + '">下一页</button>';

        html += '<span class="page-info">第 ' + coursesState.startPage + ' / ' + coursesState.totalPage + ' 页</span>';

        pagination.innerHTML = html;

        pagination.querySelectorAll('button[data-page]').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var page = parseInt(btn.getAttribute('data-page'));
                if (page >= 1 && page <= coursesState.totalPage) {
                    loadCourses(page);
                }
            });
        });
    }

    // ========== 成绩录入页面 ==========
    var inputState = { startPage: 1, pageSize: 10, totalPage: 1 };

    function showInputPage() {
        if (!currentCourse) return;

        document.getElementById('examCourseNo').value = currentCourse.CourseNo || '';
        document.getElementById('examCourseName').value = currentCourse.CourseName || '';
        document.getElementById('inputCourseTitle').textContent = '课程：' + (currentCourse.CourseName || '');

        loadInputStudents(1);
        bindBatchSubmit();
        bindBackToCourses();
    }

    function loadInputStudents(page) {
        inputState.startPage = page || 1;
        studentScores = {};

        ajaxGet(getContextPath() + '/findSelection', {
            courseNo: currentCourse.CourseNo,
            status: 1,
            startPage: inputState.startPage,
            pageSize: inputState.pageSize
        }, function (res) {
            var tbody = document.getElementById('inputStudentsBody');
            var pagination = document.getElementById('inputPagination');

            if (isSuccess(res)) {
                var data = res.data || {};
                var list = data.list || [];
                var pageData = data.page;
                inputState.totalPage = calcTotalPage(pageData);

                renderInputStudentsTable(list);
                renderInputPagination();
            } else {
                tbody.innerHTML = '<tr><td colspan="5" class="empty-tip">暂无学生数据</td></tr>';
                pagination.innerHTML = '';
            }
        });
    }

    function renderInputStudentsTable(list) {
        var tbody = document.getElementById('inputStudentsBody');
        if (!list || list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="empty-tip">暂无选课学生</td></tr>';
            return;
        }

        var html = '';
        list.forEach(function (item) {
            var studentNo = escapeHtml(item.StudentNo || item.studentNo || '');
            var studentName = escapeHtml(item.StudentName || item.studentName || '--');
            var className = escapeHtml(item.ClassName || item.className || '--');
            var selId = item.Id || item.id || '';
            var gradeScore = item.gradeScore;
            var hasGrade = gradeScore !== null && gradeScore !== undefined && gradeScore !== '';

            if (hasGrade) {
                html += '<tr>'
                    + '<td>' + studentNo + '</td>'
                    + '<td>' + studentName + '</td>'
                    + '<td>' + className + '</td>'
                    + '<td><span class="score-display">' + gradeScore + '</span></td>'
                    + '<td><button class="btn btn-default btn-sm" disabled>已录入</button></td>'
                    + '</tr>';
            } else {
                html += '<tr>'
                    + '<td>' + studentNo + '</td>'
                    + '<td>' + studentName + '</td>'
                    + '<td>' + className + '</td>'
                    + '<td><input type="number" class="score-input" min="0" max="100" placeholder="输入成绩" data-student-no="' + studentNo + '" data-sel-id="' + selId + '"></td>'
                    + '<td><button class="btn btn-primary btn-sm submit-single-btn" data-student-no="' + studentNo + '" data-sel-id="' + selId + '">提交</button></td>'
                    + '</tr>';
            }
        });
        tbody.innerHTML = html;

        tbody.querySelectorAll('.submit-single-btn').forEach(function (btn) {
            btn.addEventListener('click', function () {
                submitSingleGrade(btn);
            });
        });
    }

    function renderInputPagination() {
        var pagination = document.getElementById('inputPagination');
        if (inputState.totalPage <= 1) {
            pagination.innerHTML = '';
            return;
        }

        var html = '';
        html += '<button class="page-btn' + (inputState.startPage <= 1 ? ' disabled' : '') + '" ' +
            (inputState.startPage <= 1 ? 'disabled' : '') +
            ' data-page="' + (inputState.startPage - 1) + '">上一页</button>';

        var start = Math.max(1, inputState.startPage - 2);
        var end = Math.min(inputState.totalPage, inputState.startPage + 2);
        for (var i = start; i <= end; i++) {
            html += '<button class="page-btn' + (i === inputState.startPage ? ' active' : '') + '" data-page="' + i + '">' + i + '</button>';
        }

        html += '<button class="page-btn' + (inputState.startPage >= inputState.totalPage ? ' disabled' : '') + '" ' +
            (inputState.startPage >= inputState.totalPage ? 'disabled' : '') +
            ' data-page="' + (inputState.startPage + 1) + '">下一页</button>';

        html += '<span class="page-info">第 ' + inputState.startPage + ' / ' + inputState.totalPage + ' 页</span>';

        pagination.innerHTML = html;

        pagination.querySelectorAll('button[data-page]').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var page = parseInt(btn.getAttribute('data-page'));
                if (page >= 1 && page <= inputState.totalPage) {
                    loadInputStudents(page);
                }
            });
        });
    }

    function submitSingleGrade(btn) {
        var studentNo = btn.getAttribute('data-student-no');
        var selId = btn.getAttribute('data-sel-id');
        var row = btn.closest('tr');
        var scoreInput = row.querySelector('.score-input');
        var score = scoreInput.value.trim();

        if (!validateScore(score)) return;

        var examTime = document.getElementById('inputExamTime').value;
        var examPlace = document.getElementById('inputExamPlace').value.trim();

        if (!examTime || !examPlace) {
            showToast('请填写完整的考试信息', 'error');
            return;
        }

        if (examTime.indexOf('T') !== -1) {
            examTime = examTime.replace('T', ' ');
        }

        var params = {
            StudentNo: studentNo,
            CourseNo: currentCourse.CourseNo,
            score: Number(score),
            ExamTime: examTime,
            ExamPlace: examPlace
        };

        ajaxPost(getContextPath() + '/addGrade', params, function (res) {
            if (isSuccess(res)) {
                showToast('成绩录入成功', 'success');
                scoreInput.disabled = true;
                btn.disabled = true;
                btn.textContent = '已录入';
                btn.classList.remove('btn-primary');
                btn.classList.add('btn-default');
            } else {
                showToast(res.data || '录入失败', 'error');
            }
        });
    }

    function bindBatchSubmit() {
        var batchBtn = document.getElementById('batchSubmitBtn');
        if (!batchBtn) return;

        batchBtn.addEventListener('click', function () {
            var examTime = document.getElementById('inputExamTime').value;
            var examPlace = document.getElementById('inputExamPlace').value.trim();

            if (!examTime || !examPlace) {
                showToast('请填写完整的考试信息', 'error');
                return;
            }

            var rows = document.querySelectorAll('#inputStudentsBody tr');
            var validCount = 0;
            var submitList = [];

            rows.forEach(function (row) {
                var scoreInput = row.querySelector('.score-input');
                var btn = row.querySelector('.submit-single-btn');
                if (!scoreInput || scoreInput.disabled) return;

                var score = scoreInput.value.trim();
                var studentNo = scoreInput.getAttribute('data-student-no');

                if (score !== '' && validateScore(score, true)) {
                    validCount++;
                    submitList.push({
                        studentNo: studentNo,
                        score: Number(score)
                    });
                }
            });

            if (validCount === 0) {
                showToast('没有可提交的成绩，请至少填写一个成绩', 'error');
                return;
            }

            if (examTime.indexOf('T') !== -1) {
                examTime = examTime.replace('T', ' ');
            }

            var completed = 0;
            var failed = 0;

            submitList.forEach(function (item) {
                ajaxPost(getContextPath() + '/addGrade', {
                    StudentNo: item.studentNo,
                    CourseNo: currentCourse.CourseNo,
                    score: item.score,
                    ExamTime: examTime,
                    ExamPlace: examPlace
                }, function (res) {
                    if (isSuccess(res)) {
                        completed++;
                    } else {
                        failed++;
                    }

                    if (completed + failed === submitList.length) {
                        showToast('提交完成：成功 ' + completed + ' 条' + (failed > 0 ? '，失败 ' + failed + ' 条' : ''), failed > 0 ? 'error' : 'success');
                        loadInputStudents(inputState.startPage);
                    }
                });
            });
        });
    }

    function bindBackToCourses() {
        var backBtn = document.getElementById('backToCoursesBtn');
        if (!backBtn) return;

        backBtn.addEventListener('click', function () {
            window.location.href = 'teacher.html?page=courses&userNo=' + encodeURIComponent(userNo) + '&name=' + encodeURIComponent(userName);
        });
    }

    function validateScore(score, silent) {
        if (score === '') {
            if (!silent) showToast('请输入成绩', 'error');
            return false;
        }
        var scoreNum = Number(score);
        if (isNaN(scoreNum) || scoreNum < 0 || scoreNum > 100) {
            if (!silent) showToast('成绩必须在0-100之间', 'error');
            return false;
        }
        return true;
    }

    // ========== 成绩查询 ==========
    var queryState = { startPage: 1, pageSize: 10, totalPage: 1 };

    function bindGradeQuery() {
        var queryBtn = document.getElementById('queryGradeBtn');
        queryBtn.addEventListener('click', function () {
            doQueryGrade(1);
        });
    }

    function doQueryGrade(page) {
        queryState.startPage = page || 1;

        var params = {
            studentNo: document.getElementById('queryStudentNo').value.trim(),
            courseName: document.getElementById('queryCourseName').value.trim(),
            className: document.getElementById('queryClassName').value.trim(),
            startPage: queryState.startPage,
            pageSize: queryState.pageSize
        };

        ajaxGet(getContextPath() + '/findGrade', params, function (res) {
            var tbody = document.getElementById('queryResultBody');
            var pagination = document.getElementById('queryPagination');

            if (isSuccess(res)) {
                var data = res.data || {};
                var list = data.list || [];

                var pageData = data.page;
                queryState.totalPage = calcTotalPage(pageData);

                renderQueryTable(list);
                renderQueryPagination();
            } else {
                tbody.innerHTML = '<tr><td colspan="8" class="empty-tip">暂无数据</td></tr>';
                pagination.innerHTML = '';
                showToast(res.data || '查询失败', 'error');
            }
        });
    }

    function renderQueryTable(list) {
        var tbody = document.getElementById('queryResultBody');
        if (!list || list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="8" class="empty-tip">暂无数据</td></tr>';
            return;
        }

        var html = '';
        list.forEach(function (item) {
            html += '<tr>'
                + '<td>' + escapeHtml(item.StudentNo || item.studentNo || '--') + '</td>'
                + '<td>' + escapeHtml(item.StudentName || item.studentName || '--') + '</td>'
                + '<td>' + escapeHtml(item.ClassName || item.className || '--') + '</td>'
                + '<td>' + escapeHtml(item.CourseName || item.courseName || '--') + '</td>'
                + '<td>' + (item.Score !== undefined ? item.Score : (item.score !== undefined && item.score !== null ? item.score : '--')) + '</td>'
                + '<td>' + escapeHtml(formatExamTime(item.ExamTime || item.examTime)) + '</td>'
                + '<td>' + escapeHtml(item.ExamPlace || item.examPlace || '--') + '</td>'
                + '<td><button class="btn btn-secondary btn-sm edit-btn" data-id="' + escapeHtml(String(item.Id !== undefined ? item.Id : (item.id || ''))) + '">修改</button></td>'
                + '</tr>';
        });
        tbody.innerHTML = html;

        tbody.querySelectorAll('.edit-btn').forEach(function (btn) {
            btn.addEventListener('click', function () {
                openEditModal(btn.getAttribute('data-id'));
            });
        });
    }

    function renderQueryPagination() {
        var pagination = document.getElementById('queryPagination');
        if (queryState.totalPage <= 1) {
            pagination.innerHTML = '';
            return;
        }

        var html = '';
        html += '<button class="page-btn' + (queryState.startPage <= 1 ? ' disabled' : '') + '" ' +
            (queryState.startPage <= 1 ? 'disabled' : '') +
            ' data-page="' + (queryState.startPage - 1) + '">上一页</button>';

        var start = Math.max(1, queryState.startPage - 2);
        var end = Math.min(queryState.totalPage, queryState.startPage + 2);
        for (var i = start; i <= end; i++) {
            html += '<button class="page-btn' + (i === queryState.startPage ? ' active' : '') + '" data-page="' + i + '">' + i + '</button>';
        }

        html += '<button class="page-btn' + (queryState.startPage >= queryState.totalPage ? ' disabled' : '') + '" ' +
            (queryState.startPage >= queryState.totalPage ? 'disabled' : '') +
            ' data-page="' + (queryState.startPage + 1) + '">下一页</button>';

        html += '<span class="page-info">第 ' + queryState.startPage + ' / ' + queryState.totalPage + ' 页</span>';

        pagination.innerHTML = html;

        pagination.querySelectorAll('button[data-page]').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var page = parseInt(btn.getAttribute('data-page'));
                if (page >= 1 && page <= queryState.totalPage) {
                    doQueryGrade(page);
                }
            });
        });
    }

    // ========== 修改成绩弹窗 ==========
    function bindEditModal() {
        var editModal = document.getElementById('editModal');
        var editCancelBtn = document.getElementById('editCancelBtn');
        var editCloseBtn = document.getElementById('editCloseBtn');
        var editConfirmBtn = document.getElementById('editConfirmBtn');

        editCancelBtn.addEventListener('click', closeEditModal);
        editCloseBtn.addEventListener('click', closeEditModal);

        editModal.addEventListener('click', function (e) {
            if (e.target === editModal) closeEditModal();
        });

        editConfirmBtn.addEventListener('click', function () {
            var id = document.getElementById('editGradeId').value;
            var score = document.getElementById('editScore').value.trim();

            if (!id) {
                showToast('成绩ID缺失', 'error');
                return;
            }
            if (score === '' || isNaN(Number(score)) || Number(score) < 0 || Number(score) > 100) {
                showToast('请输入0-100之间的成绩', 'error');
                return;
            }

            ajaxPost(getContextPath() + '/updateGrade', { id: id, score: Number(score) }, function (res) {
                if (isSuccess(res)) {
                    showToast('修改成功', 'success');
                    closeEditModal();
                    doQueryGrade(queryState.startPage);
                } else {
                    showToast(res.data || '修改失败', 'error');
                }
            });
        });
    }

    function openEditModal(gradeId) {
        document.getElementById('editGradeId').value = gradeId || '';
        document.getElementById('editScore').value = '';
        document.getElementById('editModal').classList.add('show');
    }

    function closeEditModal() {
        document.getElementById('editModal').classList.remove('show');
        document.getElementById('editGradeId').value = '';
        document.getElementById('editScore').value = '';
    }

    // ========== 退出登录 ==========
    function bindLogout() {
        var logoutBtn = document.querySelector('.logout-btn');
        if (logoutBtn) {
            logoutBtn.addEventListener('click', function (e) {
                e.preventDefault();
                if (confirm('确认退出登录？')) {
                    window.location.href = 'login.html';
                }
            });
        }
    }

    // ========== 页面加载 ==========
    document.addEventListener('DOMContentLoaded', init);

})();
