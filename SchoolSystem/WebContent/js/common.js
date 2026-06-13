/**
 * 成绩管理系统 - 公共工具库
 * 依赖：原生 XMLHttpRequest，无第三方依赖
 */

(function (window) {
  'use strict';

  // ========================================
  // 消息提示容器初始化（仅一次）
  // ========================================
  function ensureMessageContainer() {
    var container = document.querySelector('.message-container');
    if (!container) {
      container = document.createElement('div');
      container.className = 'message-container';
      document.body.appendChild(container);
    }
    return container;
  }

  // ========================================
  // AJAX GET 请求
  // @param {string} url - 请求地址
  // @param {object} params - 查询参数对象
  // @param {function} callback - 回调函数 callback(result)
  // ========================================
  function ajaxGet(url, params, callback) {
    // 拼接 URL 参数
    if (params && typeof params === 'object') {
      var queryString = buildQueryString(params);
      if (queryString) {
        url += (url.indexOf('?') === -1 ? '?' : '&') + queryString;
      }
    }

    var xhr = new XMLHttpRequest();
    xhr.open('GET', url, true);
    xhr.setRequestHeader('X-Requested-With', 'XMLHttpRequest');

    xhr.onreadystatechange = function () {
      if (xhr.readyState === 4) {
        handleResponse(xhr, callback);
      }
    };

    xhr.onerror = function () {
      showMessage('网络请求失败，请检查网络连接', 'error');
      if (callback) callback({ flag: 'error', data: null });
    };

    xhr.send(null);
  }

  // ========================================
  // AJAX POST 请求
  // @param {string} url - 请求地址
  // @param {object} params - 表单参数对象
  // @param {function} callback - 回调函数 callback(result)
  // ========================================
  function ajaxPost(url, params, callback) {
    var body = '';
    if (params && typeof params === 'object') {
      body = buildQueryString(params);
    }

    var xhr = new XMLHttpRequest();
    xhr.open('POST', url, true);
    xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
    xhr.setRequestHeader('X-Requested-With', 'XMLHttpRequest');

    xhr.onreadystatechange = function () {
      if (xhr.readyState === 4) {
        handleResponse(xhr, callback);
      }
    };

    xhr.onerror = function () {
      showMessage('网络请求失败，请检查网络连接', 'error');
      if (callback) callback({ flag: 'error', data: null });
    };

    xhr.send(body);
  }

  // ========================================
  // 处理 AJAX 响应
  // ========================================
  function handleResponse(xhr, callback) {
    if (xhr.status >= 200 && xhr.status < 300) {
      try {
        var result = JSON.parse(xhr.responseText);
        if (callback) callback(result);
      } catch (e) {
        showMessage('服务器返回数据格式错误', 'error');
        if (callback) callback({ flag: 'error', data: null });
      }
    } else if (xhr.status === 403) {
      showMessage('登录已过期，请重新登录', 'error');
      setTimeout(function () {
        window.location.href = 'login.html';
      }, 1500);
    } else {
      showMessage('服务器请求失败（' + xhr.status + '）', 'error');
      if (callback) callback({ flag: 'error', data: null });
    }
  }

  // ========================================
  // 构建查询字符串
  // @param {object} params - 参数对象
  // @returns {string} - 编码后的查询字符串
  // ========================================
  function buildQueryString(params) {
    var parts = [];
    for (var key in params) {
      if (params.hasOwnProperty(key) && params[key] !== undefined && params[key] !== null) {
        parts.push(encodeURIComponent(key) + '=' + encodeURIComponent(params[key]));
      }
    }
    return parts.join('&');
  }

  // ========================================
  // 显示提示消息
  // @param {string} text - 消息文本
  // @param {string} type - 消息类型 'success' 或 'error'
  // ========================================
  function showMessage(text, type) {
    var container = ensureMessageContainer();

    var item = document.createElement('div');
    item.className = 'message-item message-' + (type || 'success');
    item.textContent = text;

    container.appendChild(item);

    // 3秒后自动消失
    setTimeout(function () {
      item.style.animation = 'messageFadeOut 0.3s ease forwards';
      setTimeout(function () {
        if (item.parentNode) {
          item.parentNode.removeChild(item);
        }
      }, 300);
    }, 3000);
  }

  // ========================================
  // 渲染分页组件
  // @param {string} containerId - 分页容器元素ID
  // @param {object} pageData - 分页数据 { total, startPage, pageSize }
  //   total: 总记录数
  //   startPage: 当前页码（从1开始）
  //   pageSize: 每页条数
  // @param {function} onPageChange - 翻页回调 onPageChange(pageNum)
  // ========================================
  function renderPagination(containerId, pageData, onPageChange) {
    var container = document.getElementById(containerId);
    if (!container) return;

    container.innerHTML = '';
    container.className = 'pagination';

    var total = pageData.total || 0;
    var currentPage = pageData.startPage || 1;
    var pageSize = pageData.pageSize || 10;
    var totalPages = Math.ceil(total / pageSize);

    // 无数据时不渲染
    if (total === 0) {
      container.innerHTML = '<span class="page-info">暂无数据</span>';
      return;
    }

    // 上一页按钮
    var prevBtn = document.createElement('button');
    prevBtn.className = 'page-btn' + (currentPage <= 1 ? ' disabled' : '');
    prevBtn.textContent = '上一页';
    if (currentPage <= 1) {
      prevBtn.disabled = true;
    } else {
      prevBtn.onclick = function () {
        if (onPageChange) onPageChange(currentPage - 1);
      };
    }
    container.appendChild(prevBtn);

    // 页码按钮
    var start = Math.max(1, currentPage - 2);
    var end = Math.min(totalPages, currentPage + 2);

    // 确保至少显示5个页码（如果总页数足够）
    if (end - start < 4) {
      if (start === 1) {
        end = Math.min(totalPages, start + 4);
      } else if (end === totalPages) {
        start = Math.max(1, end - 4);
      }
    }

    // 第一页
    if (start > 1) {
      container.appendChild(createPageBtn(1, currentPage, onPageChange));
      if (start > 2) {
        var ellipsis = document.createElement('span');
        ellipsis.className = 'page-info';
        ellipsis.textContent = '...';
        container.appendChild(ellipsis);
      }
    }

    // 中间页码
    for (var i = start; i <= end; i++) {
      container.appendChild(createPageBtn(i, currentPage, onPageChange));
    }

    // 最后一页
    if (end < totalPages) {
      if (end < totalPages - 1) {
        var ellipsis2 = document.createElement('span');
        ellipsis2.className = 'page-info';
        ellipsis2.textContent = '...';
        container.appendChild(ellipsis2);
      }
      container.appendChild(createPageBtn(totalPages, currentPage, onPageChange));
    }

    // 下一页按钮
    var nextBtn = document.createElement('button');
    nextBtn.className = 'page-btn' + (currentPage >= totalPages ? ' disabled' : '');
    nextBtn.textContent = '下一页';
    if (currentPage >= totalPages) {
      nextBtn.disabled = true;
    } else {
      nextBtn.onclick = function () {
        if (onPageChange) onPageChange(currentPage + 1);
      };
    }
    container.appendChild(nextBtn);

    // 页码信息
    var info = document.createElement('span');
    info.className = 'page-info';
    info.textContent = '共 ' + total + ' 条，第 ' + currentPage + '/' + totalPages + ' 页';
    container.appendChild(info);
  }

  // 创建页码按钮
  function createPageBtn(pageNum, currentPage, onPageChange) {
    var btn = document.createElement('button');
    btn.className = 'page-btn' + (pageNum === currentPage ? ' active' : '');
    btn.textContent = pageNum;
    if (pageNum !== currentPage) {
      btn.onclick = function () {
        if (onPageChange) onPageChange(pageNum);
      };
    }
    return btn;
  }

  // ========================================
  // 获取 URL 查询参数
  // @param {string} name - 参数名
  // @returns {string|null} - 参数值，不存在返回 null
  // ========================================
  function getQueryParam(name) {
    var search = window.location.search.substring(1);
    var pairs = search.split('&');
    for (var i = 0; i < pairs.length; i++) {
      var eqIndex = pairs[i].indexOf('=');
      if (eqIndex === -1) continue;
      var key = pairs[i].substring(0, eqIndex);
      var value = pairs[i].substring(eqIndex + 1);
      if (decodeURIComponent(key) === name) {
        return value ? decodeURIComponent(value.replace(/\+/g, '%20')) : null;
      }
    }
    return null;
  }

  // ========================================
  // 获取项目上下文路径
  // @returns {string} - 上下文路径
  // ========================================
  function getContextPath() {
    var path = window.location.pathname;
    var contextPath = path.substring(0, path.indexOf('/', 1));
    return contextPath || '';
  }

  // ========================================
  // 挂载到全局
  // ========================================
  window.ajaxGet = ajaxGet;
  window.ajaxPost = ajaxPost;
  window.showMessage = showMessage;
  window.renderPagination = renderPagination;
  window.getQueryParam = getQueryParam;
  window.getContextPath = getContextPath;

})(window);
