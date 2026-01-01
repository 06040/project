#!/usr/bin/env python3
"""
📊 Тестирование API системы мониторинга сервисов
"""

import requests
import json
import sys
from datetime import datetime, timedelta

class MonitoringSystemTester:
    def __init__(self, base_url="http://localhost:8080"):
        self.base_url = base_url
        self.session = requests.Session()
        self.session.auth = ('admin', 'admin123')
        
    def print_result(self, test_name, success, details=""):
        """Вывод результата теста"""
        if success:
            print(f"✅ {test_name}: УСПЕХ")
        else:
            print(f"❌ {test_name}: ОШИБКА")
        if details:
            print(f"   📝 {details}")
        return success
    
    def test_connection(self):
        """Проверка подключения к приложению"""
        try:
            response = requests.get(f"{self.base_url}/actuator/health")
            if response.status_code == 200:
                return self.print_result("Проверка подключения", True)
        except:
            pass
        return self.print_result("Проверка подключения", False, "Приложение не запущено")
    
    def test_authentication(self):
        """Тестирование аутентификации"""
        tests = [
            ("Публичный endpoint", "/api/test/public", None, 200),
            ("Защищенный без авторизации", "/api/test/user", None, 401),
            ("С авторизацией пользователя", "/api/test/user", ('user', 'user123'), 200),
            ("С авторизацией администратора", "/api/test/admin", ('admin', 'admin123'), 200),
        ]
        
        all_passed = True
        for name, endpoint, auth, expected_code in tests:
            headers = {'Content-Type': 'application/json'}
            if auth:
                response = requests.get(f"{self.base_url}{endpoint}", auth=auth, headers=headers)
            else:
                response = requests.get(f"{self.base_url}{endpoint}", headers=headers)
            
            passed = response.status_code == expected_code
            all_passed &= passed
            self.print_result(name, passed, f"Код: {response.status_code}")
        
        return all_passed
    
    def test_service_crud(self):
        """Тестирование CRUD операций сервисов"""
        print("\n🔧 Тестирование CRUD операций:")
        
        # 1. Создание сервиса
        service_data = {
            "name": "GitHub API",
            "serviceUrl": "https://api.github.com",
            "healthEndpoint": "/rate_limit"
        }
        
        response = self.session.post(
            f"{self.base_url}/api/services",
            json=service_data,
            headers={'Content-Type': 'application/json'}
        )
        
        if response.status_code not in [200, 201]:
            return self.print_result("Создание сервиса", False, f"Код: {response.status_code}")
        
        service = response.json()
        service_id = service.get('id')
        self.print_result("Создание сервиса", True, f"ID: {service_id}")
        
        # 2. Получение сервиса
        response = self.session.get(f"{self.base_url}/api/services/{service_id}")
        if response.status_code == 200:
            self.print_result("Получение сервиса", True)
        else:
            self.print_result("Получение сервиса", False)
            return False
        
        # 3. Получение списка сервисов
        response = self.session.get(f"{self.base_url}/api/services")
        if response.status_code == 200 and len(response.json()) > 0:
            self.print_result("Список сервисов", True, f"Найдено: {len(response.json())} сервисов")
        else:
            self.print_result("Список сервисов", False)
            return False
        
        # 4. Тестирование статистики
        response = self.session.get(f"{self.base_url}/api/stats/{service_id}")
        if response.status_code == 200:
            self.print_result("Статистика сервиса", True)
        else:
            self.print_result("Статистика сервиса", False, "Статистика пока недоступна")
        
        return True
    
    def test_web_interface(self):
        """Тестирование веб-интерфейса"""
        print("\n🌐 Тестирование веб-интерфейса:")
        
        endpoints = [
            ("Главная страница", "/", 200),
            ("Дашборд", "/dashboard", 200),
            ("H2 Console", "/h2-console", 200),
        ]
        
        all_passed = True
        for name, endpoint, expected_code in endpoints:
            response = requests.get(f"{self.base_url}{endpoint}")
            passed = response.status_code == expected_code
            all_passed &= passed
            self.print_result(name, passed, f"Код: {response.status_code}")
        
        return all_passed
    
    def run_all_tests(self):
        """Запуск всех тестов"""
        print("=" * 60)
        print("🧪 ТЕСТИРОВАНИЕ СИСТЕМЫ МОНИТОРИНГА")
        print("=" * 60)
        print(f"Время начала: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
        print(f"Базовый URL: {self.base_url}")
        print("=" * 60)
        
        tests = [
            ("Проверка подключения", self.test_connection),
            ("Веб-интерфейс", self.test_web_interface),
            ("Аутентификация", self.test_authentication),
            ("API сервисов", self.test_service_crud),
        ]
        
        results = []
        for test_name, test_func in tests:
            print(f"\n📋 {test_name.upper()}:")
            try:
                result = test_func()
                results.append((test_name, result))
            except Exception as e:
                print(f"⚠️ Исключение: {str(e)}")
                results.append((test_name, False))
        
        # Вывод результатов
        print("\n" + "=" * 60)
        print("📊 СВОДКА РЕЗУЛЬТАТОВ:")
        print("=" * 60)
        
        passed = 0
        for test_name, result in results:
            status = "✅ УСПЕХ" if result else "❌ ОШИБКА"
            print(f"{test_name}: {status}")
            if result:
                passed += 1
        
        total = len(results)
        print(f"\n📈 Результат: {passed}/{total} тестов пройдено успешно")
        
        if passed == total:
            print("\n🎉 ВСЕ ТЕСТЫ ПРОЙДЕНЫ УСПЕШНО!")
        else:
            print(f"\n⚠️ Найдены проблемы: {total - passed} тестов не пройдено")
        
        return passed == total

def main():
    """Основная функция"""
    import argparse
    
    parser = argparse.ArgumentParser(description='Тестирование системы мониторинга')
    parser.add_argument('--url', default='http://localhost:8080',
                       help='Базовый URL приложения')
    
    args = parser.parse_args()
    
    tester = MonitoringSystemTester(args.url)
    success = tester.run_all_tests()
    
    sys.exit(0 if success else 1)

if __name__ == "__main__":
    main()