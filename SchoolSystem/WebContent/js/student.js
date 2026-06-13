/**
 * student.js - 学生端页面逻辑（顶部导航版本）
 */

(function () {
    'use strict';

    var userNo = getQueryParam('userNo') || '';
    var userName = getQueryParam('name') || '';
    var currentPage = getQueryParam('page') || 'course';

    var coursePage = { current: 1, total: 1, pageSize: 10 };
    var gradePage = { current: 1, total: 1, pageSize: 10 };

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

    // ========== 初始化 ==========
    function init() {
        if (!userNo) {
            window.location.href = 'login.html';
            return;
        }
        document.getElementById('userName').textContent = userName || '--';
        document.getElementById('userNo').textContent = userNo || '--';

        updateNavLinks();
        showPage(currentPage);
        bindGradeSearchEvents();
        bindLogout();
    }

    // ========== 更新导航链接 ==========
    function updateNavLinks() {
        var navItems = document.querySelectorAll('.side-nav-item');
        navItems.forEach(function (item) {
            var page = item.getAttribute('data-page');
            item.href = 'student.html?page=' + page + '&userNo=' + encodeURIComponent(userNo) + '&name=' + encodeURIComponent(userName);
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

        if (page === 'course') {
            coursePage.current = 1;
            loadCourseList();
        } else if (page === 'grade') {
            gradePage.current = 1;
            loadGradeList();
        }
    }

    // ========== 成绩搜索事件绑定 ==========
    function bindGradeSearchEvents() {
        var searchBtn = document.getElementById('gradeSearchBtn');
        var resetBtn = document.getElementById('gradeResetBtn');

        if (searchBtn) {
            searchBtn.addEventListener('click', function () {
                gradePage.current = 1;
                loadGradeList();
            });
        }

        if (resetBtn) {
            resetBtn.addEventListener('click', function () {
                document.getElementById('gradeCourseName').value = '';
                gradePage.current = 1;
                loadGradeList();
            });
        }

        var courseNameInput = document.getElementById('gradeCourseName');
        if (courseNameInput) {
            courseNameInput.addEventListener('keydown', function (e) {
                if (e.key === 'Enter') {
                    gradePage.current = 1;
                    loadGradeList();
                }
            });
        }
    }

    // ========== 选课功能 ==========

    function loadCourseList() {
        ajaxGet(getContextPath() + '/findCourse', {
            startPage: coursePage.current,
            pageSize: coursePage.pageSize
        }, function (res) {
            var tbody = document.getElementById('courseTableBody');
            if (!isSuccess(res) || !res.data || !res.data.list || res.data.list.length === 0) {
                tbody.innerHTML = '<tr><td colspan="6" class="empty-tip">暂无课程数据</td></tr>';
                document.getElementById('coursePagination').innerHTML = '';
                document.getElementById('courseCount').textContent = '0';
                return;
            }

            var list = res.data.list;
            var selectionMap = {};

            ajaxGet(getContextPath() + '/findSelection', {
                studentNo: userNo,
                startPage: 1,
                pageSize: 9999
            }, function (selRes) {
                if (isSuccess(selRes) && selRes.data && selRes.data.list) {
                    selRes.data.list.forEach(function (item) {
                        var cno = item.CourseNo || item.courseNo || '';
                        if (cno) selectionMap[cno] = item;
                    });
                }
                renderCourseTable(list, selectionMap, res.data.page);
            });
        });
    }

    function renderCourseTable(list, selectionMap, pageData) {
        var tbody = document.getElementById('courseTableBody');
        var html = '';
        list.forEach(function (item) {
            var courseNo = item.CourseNo || item.courseNo || '';
            var selItem = selectionMap[courseNo];
            var status, statusClass, actionHtml;

            if (!selItem) {
                status = '未选课';
                statusClass = 'status-unregistered';
                actionHtml = '<button class="btn btn-primary select-course-btn" data-course-no="' + escapeHtml(courseNo) + '">选课</button>';
            } else {
                var status = selItem.Status !== undefined ? selItem.Status : selItem.status;
                var isRegistered = (status === 1 || status === '1' || status === true);
                var selectionId = selItem.Id !== undefined ? selItem.Id : (selItem.id || '');

                if (isRegistered) {
                    status = '已注册';
                    statusClass = 'status-registered';
                    actionHtml = '<button class="btn btn-selected" disabled>已注册</button>';
                } else {
                    status = '未注册';
                    statusClass = 'status-unregistered';
                    actionHtml = '<button class="btn btn-primary register-selection-btn" data-id="' + escapeHtml(String(selectionId)) + '">注册</button>';
                }
            }

            html += '<tr>' +
                '<td>' + escapeHtml(courseNo) + '</td>' +
                '<td><strong>' + escapeHtml(item.CourseName || item.courseName || '') + '</strong></td>' +
                '<td><span class="stat-num" style="font-size:14px;">' + escapeHtml(String(item.Credit || item.credit || '')) + '</span></td>' +
                '<td>' + escapeHtml(item.teacherName || item.teacher_name || '') + '</td>' +
                '<td><span class="status-tag ' + statusClass + '">' + status + '</span></td>' +
                '<td>' + actionHtml + '</td></tr>';
        });
        tbody.innerHTML = html;

        tbody.querySelectorAll('.select-course-btn').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var courseNo = this.getAttribute('data-course-no');
                if (courseNo) window._selectCourse(courseNo);
            });
        });

        tbody.querySelectorAll('.register-selection-btn').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var id = this.getAttribute('data-id');
                if (id) window._registerSelection(id);
            });
        });

        document.getElementById('courseCount').textContent = pageData ? pageData.total : list.length;

        coursePage.total = calcTotalPage(pageData);
        renderPagination('coursePagination', coursePage, loadCourseList);
    }

    window._selectCourse = function (courseNo) {
        if (!courseNo) return;
        if (!confirm('确认选择该课程？')) return;

        ajaxPost(getContextPath() + '/selectCourse', {
            StudentNo: userNo,
            CourseNo: courseNo
        }, function (res) {
            if (isSuccess(res)) {
                showMessage('选课成功', 'success');
                loadCourseList();
            } else {
                showMessage(res.data || '选课失败', 'error');
            }
        });
    };

    window._registerSelection = function (id) {
        if (!id) return;
        if (!confirm('确认注册该课程？')) return;

        ajaxPost(getContextPath() + '/registerSelection', { id: id }, function (res) {
            if (isSuccess(res)) {
                showMessage('注册成功', 'success');
                loadCourseList();
            } else {
                showMessage(res.data || '注册失败', 'error');
            }
        });
    };

    // ========== 成绩查询（支持按课程名称搜索） ==========

    function updateGradeStats() {
        ajaxGet(getContextPath() + '/studentGradeStats', {
            studentNo: userNo
        }, function (res) {
            if (res && res.flag === 'success' && res.data) {
                var stats = res.data.stats || {};
                document.getElementById('avgScore').textContent = stats.avgScore !== undefined ? stats.avgScore : '--';
                document.getElementById('maxScore').textContent = stats.maxScore !== undefined ? stats.maxScore : '--';
                document.getElementById('minScore').textContent = stats.minScore !== undefined ? stats.minScore : '--';
                document.getElementById('totalCredit').textContent = stats.totalCredit !== undefined ? stats.totalCredit : '0';
            }
        });
    }

    function loadGradeList() {
        var courseName = document.getElementById('gradeCourseName')
            ? document.getElementById('gradeCourseName').value.trim()
            : '';

        var params = {
            studentNo: userNo,
            startPage: gradePage.current,
            pageSize: gradePage.pageSize
        };
        if (courseName) {
            params.courseName = courseName;
        }

        ajaxGet(getContextPath() + '/findGrade', params, function (res) {
            var tbody = document.getElementById('gradeTableBody');
            if (!res || res.flag !== 'success' || !res.data || !res.data.list || res.data.list.length === 0) {
                tbody.innerHTML = '<tr><td colspan="6" class="empty-tip">' + (courseName ? '未找到匹配成绩' : '暂无成绩数据') + '</td></tr>';
                document.getElementById('gradePagination').innerHTML = '';
                document.getElementById('gradeCount').textContent = '0';
                if (!courseName) {
                    document.getElementById('avgScore').textContent = '--';
                    document.getElementById('maxScore').textContent = '--';
                    document.getElementById('minScore').textContent = '--';
                    document.getElementById('totalCredit').textContent = '0';
                }
                return;
            }

            var list = res.data.list;
            var html = '';
            list.forEach(function (item) {
                var rawScore = item.Score !== undefined ? item.Score : item.score;
                var score = (rawScore !== undefined && rawScore !== null) ? parseFloat(rawScore) : null;
                var gradeLevel = '--';
                var gradeClass = '';

                if (score !== null && !isNaN(score)) {
                    if (score >= 90) {
                        gradeLevel = '优秀';
                        gradeClass = 'grade-excellent';
                    } else if (score >= 80) {
                        gradeLevel = '良好';
                        gradeClass = 'grade-good';
                    } else if (score >= 60) {
                        gradeLevel = '及格';
                        gradeClass = 'grade-pass';
                    } else {
                        gradeLevel = '不及格';
                        gradeClass = 'grade-fail';
                    }
                }

                html += '<tr>' +
                    '<td>' + escapeHtml(item.CourseNo || item.courseNo || '') + '</td>' +
                    '<td><strong>' + escapeHtml(item.CourseName || item.courseName || '') + '</strong></td>' +
                    '<td><span class="' + gradeClass + '">' + (score !== null ? score : '--') + '</span></td>' +
                    '<td><span class="' + gradeClass + '">' + gradeLevel + '</span></td>' +
                    '<td>' + escapeHtml(item.ExamTime || item.examTime || '') + '</td>' +
                    '<td>' + escapeHtml(item.ExamPlace || item.examPlace || item.exam_place || '') + '</td>' +
                    '</tr>';
            });
            tbody.innerHTML = html;

            var pageData = res.data.page;
            document.getElementById('gradeCount').textContent = pageData ? pageData.total : list.length;
            gradePage.total = calcTotalPage(pageData);
            renderPagination('gradePagination', gradePage, loadGradeList);
        });

        if (!courseName) {
            updateGradeStats();
        }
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

    // ========== 分页渲染 ==========

    function renderPagination(containerId, pageState, loadFn) {
        var container = document.getElementById(containerId);
        if (pageState.total <= 1) {
            container.innerHTML = '';
            return;
        }

        var html = '';
        html += '<button class="page-btn' + (pageState.current <= 1 ? ' disabled' : '') + '" ' +
            (pageState.current <= 1 ? 'disabled' : '') +
            ' data-page="' + (pageState.current - 1) + '">上一页</button>';

        html += '<span class="page-info">第 ' + pageState.current + ' / ' + pageState.total + ' 页</span>';

        html += '<button class="page-btn' + (pageState.current >= pageState.total ? ' disabled' : '') + '" ' +
            (pageState.current >= pageState.total ? 'disabled' : '') +
            ' data-page="' + (pageState.current + 1) + '">下一页</button>';

        container.innerHTML = html;

        container.querySelectorAll('button').forEach(function (btn) {
            btn.addEventListener('click', function () {
                if (this.disabled) return;
                var page = parseInt(this.getAttribute('data-page'));
                if (isNaN(page) || page < 1 || page > pageState.total) return;
                pageState.current = page;
                loadFn();
            });
        });
    }

    // ========== 工具函数 ==========

    function escapeHtml(str) {
        if (typeof str !== 'string') return str;
        return str.replace(/&/g, '&amp;')
                  .replace(/</g, '&lt;')
                  .replace(/>/g, '&gt;')
                  .replace(/"/g, '&quot;')
                  .replace(/'/g, '&#39;');
    }

    document.addEventListener('DOMContentLoaded', init);

})();
