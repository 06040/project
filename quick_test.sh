#!/bin/bash
# ⚡ Быстрая проверка системы мониторинга

echo "⚡ Быстрая проверка системы мониторинга"
echo "======================================="

URL="http://localhost:8080"

# Проверка запуска
echo -n "Проверка запуска приложения... "
if curl -s "$URL" > /dev/null; then
    echo "✅ ЗАПУЩЕНО"
else
    echo "❌ НЕ ЗАПУЩЕНО"
    exit 1
fi

# Основные страницы
echo "Проверка основных страниц:"
for page in "/" "/dashboard" "/h2-console"; do
    echo -n "  $page ... "
    if curl -s -o /dev/null -w "%{http_code}" "$URL$page" | grep -q "200"; then
        echo "✅"
    else
        echo "❌"
    fi
done

# Проверка здоровья
echo -n "Проверка здоровья... "
health=$(curl -s "$URL/actuator/health")
if echo "$health" | grep -q '"status":"UP"'; then
    echo "✅ ЗДОРОВ"
else
    echo "❌ ПРОБЛЕМЫ"
fi

# Проверка API
echo "Проверка API:"
echo -n "  Публичный endpoint... "
if curl -s "$URL/api/test/public" | grep -q "public"; then
    echo "✅"
else
    echo "❌"
fi

echo -n "  Администратор... "
if curl -s -u admin:admin123 "$URL/api/test/admin" | grep -q "admin"; then
    echo "✅"
else
    echo "❌"
fi

echo ""
echo "📊 Сводка:"
echo "  Приложение: $URL"
echo "  Администратор: admin / admin123"
echo "  Пользователь: user / user123"
echo "  H2 Console: $URL/h2-console"
echo ""
echo "🚀 Система готова к работе!"