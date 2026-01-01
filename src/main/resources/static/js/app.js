// Основные JavaScript функции для мониторинга

$(document).ready(function() {
    console.log('Мониторинг сервисов загружен');
    
    // Автоматическое закрытие уведомлений
    setTimeout(function() {
        $('.alert-auto').fadeOut('slow', function() {
            $(this).remove();
        });
    }, 5000);
    
    // Подтверждение удаления
    $('.confirm-delete').on('click', function(e) {
        if (!confirm('Вы уверены, что хотите удалить этот сервис?')) {
            e.preventDefault();
            return false;
        }
    });
    
    // Обновление статусов каждые 30 секунд
    if (window.location.pathname === '/dashboard' || window.location.pathname === '/') {
        setInterval(refreshStatus, 30000);
    }
});

// Функция обновления статусов
function refreshStatus() {
    $.ajax({
        url: '/api/services/summary',
        type: 'GET',
        success: function(data) {
            updateStatusBadges(data);
        },
        error: function() {
            console.log('Ошибка при обновлении статусов');
        }
    });
}

// Обновление индикаторов статуса
function updateStatusBadges(data) {
    $('.status-up-count').text(data.upCount || 0);
    $('.status-down-count').text(data.downCount || 0);
    $('.status-unknown-count').text(data.unknownCount || 0);
    $('.total-services-count').text(data.total || 0);
}

// Форматирование даты
function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleString('ru-RU', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

// Форматирование времени назад
function timeAgo(dateString) {
    const date = new Date(dateString);
    const now = new Date();
    const seconds = Math.floor((now - date) / 1000);
    
    if (seconds < 60) return 'только что';
    
    const minutes = Math.floor(seconds / 60);
    if (minutes < 60) return `${minutes} мин назад`;
    
    const hours = Math.floor(minutes / 60);
    if (hours < 24) return `${hours} ч назад`;
    
    const days = Math.floor(hours / 24);
    return `${days} дн назад`;
}

// Инициализация графиков
function initChart(chartId, type, data, options) {
    const ctx = document.getElementById(chartId);
    if (!ctx) return null;
    
    return new Chart(ctx, {
        type: type,
        data: data,
        options: options
    });
}

// Модальное окно
function showModal(title, content) {
    $('#modalTitle').text(title);
    $('#modalBody').html(content);
    $('#mainModal').modal('show');
}

// Отображение ошибки
function showError(message) {
    const alertHtml = `
        <div class="alert alert-danger alert-dismissible fade show alert-auto" role="alert">
            <i class="bi bi-exclamation-triangle-fill me-2"></i>
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    `;
    $('.alerts-container').prepend(alertHtml);
}

// Отображение успеха
function showSuccess(message) {
    const alertHtml = `
        <div class="alert alert-success alert-dismissible fade show alert-auto" role="alert">
            <i class="bi bi-check-circle-fill me-2"></i>
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    `;
    $('.alerts-container').prepend(alertHtml);
}

// Загрузка данных сервиса
function loadServiceDetails(serviceId) {
    $.ajax({
        url: '/api/services/' + serviceId,
        type: 'GET',
        success: function(service) {
            // Обновляем информацию на странице
            $('#serviceName').text(service.name);
            $('#serviceUrl').text(service.serviceUrl);
            $('#serviceStatus').removeClass('status-up status-down status-unknown')
                .addClass('status-' + service.currentStatus.toLowerCase())
                .text(service.currentStatus);
            
            // Загружаем статистику
            loadServiceStats(serviceId);
        },
        error: function() {
            showError('Не удалось загрузить данные сервиса');
        }
    });
}

// Загрузка статистики сервиса
function loadServiceStats(serviceId) {
    const from = $('#dateFrom').val() || new Date(Date.now() - 24*60*60*1000).toISOString();
    const to = $('#dateTo').val() || new Date().toISOString();
    
    $.ajax({
        url: `/api/stats/${serviceId}?from=${encodeURIComponent(from)}&to=${encodeURIComponent(to)}`,
        type: 'GET',
        success: function(stats) {
            updateStatsDisplay(stats);
            updateChart(stats);
        },
        error: function() {
            showError('Не удалось загрузить статистику');
        }
    });
}

// Обновление отображения статистики
function updateStatsDisplay(stats) {
    $('#availabilityPercentage').text(stats.availabilityPercentage.toFixed(2) + '%');
    $('#totalChecks').text(stats.totalChecks);
    $('#successfulChecks').text(stats.successfulChecks);
    $('#failedChecks').text(stats.failedChecks);
    $('#avgResponseTime').text(stats.avgResponseTime ? stats.avgResponseTime.toFixed(2) + 'мс' : 'N/A');
}

// Обновление графика
function updateChart(stats) {
    // Здесь будет логика обновления графика
    // Пока просто заглушка
    console.log('Обновление графика с данными:', stats);
}
