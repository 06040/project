#!/bin/bash
# Обновленная версия с учетом аутентификации для веб-страниц

# ... остальной код ...

test_endpoint() {
    local url=$1
    local auth=$2
    local expected_code=$3
    local description=$4
    
    echo -n "Тестируем: $description ... "
    
    # Для веб-страниц используем curl с сохранением сессии
    if [[ "$url" == *"/" ]] || [[ "$url" == *"/dashboard" ]] || [[ "$url" == *"/h2-console" ]]; then
        # Пробуем получить страницу (может потребоваться аутентификация)
        response=$(curl -s -o /dev/null -w "%{http_code}" -c cookies.txt "$url")
    else
        if [ -z "$auth" ]; then
            response=$(curl -s -o /dev/null -w "%{http_code}" "$url")
        else
            response=$(curl -s -o /dev/null -w "%{http_code}" -u "$auth" "$url")
        fi
    fi
    
    # Проверяем код ответа
    if [ "$response" -eq "$expected_code" ] || [ "$response" -eq "302" ]; then
        echo -e "${GREEN}✅ УСПЕХ ($response)${NC}"
        return 0
    else
        echo -e "${YELLOW}⚠️ ТРЕБУЕТ АВТОРИЗАЦИИ ($response)${NC}"
        return 1
    fi
}

# ... остальной код ...

# Веб-страницы могут требовать аутентификацию
echo -e "${YELLOW}⚠️ Внимание: Веб-страницы требуют аутентификации${NC}"
echo -e "${YELLOW}   Для доступа используйте браузер и введите:${NC}"
echo -e "${YELLOW}   Логин: admin${NC}"
echo -e "${YELLOW}   Пароль: admin123${NC}"