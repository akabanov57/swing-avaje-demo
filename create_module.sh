#!/bin/bash

# Проверяем, передано ли имя модуля
if [ -z "$1" ]; then
    echo "Ошибка: Укажите имя модуля."
    echo "Использование: $0 <имя_модуля>"
    exit 1
fi

MODULE_NAME=$1

echo "🚀 Создание Gradle-модуля: $MODULE_NAME..."

# 1. Создаем структуру директорий (используем тот самый синтаксис)
mkdir -p "$MODULE_NAME"/src/{main,test}/{java,resources}

# 2. Создаем пустой файл build.gradle (или build.gradle.kts)
# Скрипт проверяет, используется ли Kotlin DSL в проекте
if [ -f "settings.gradle.kts" ]; then
    BUILD_FILE="$MODULE_NAME/build.gradle.kts"
    touch "$BUILD_FILE"
    echo '// Настройки модуля' >> "$BUILD_FILE"

    # Автоматически добавляем модуль в settings.gradle.kts
    echo "include(\":$MODULE_NAME\")" >> settings.gradle.kts
    echo "✅ Модуль добавлен в settings.gradle.kts"
else
    BUILD_FILE="$MODULE_NAME/build.gradle"
    touch "$BUILD_FILE"
    echo '// Настройки модуля' >> "$BUILD_FILE"

    # Автоматически добавляем модуль в settings.gradle
    echo "include ':$MODULE_NAME'" >> settings.gradle
    echo "✅ Модуль добавлен в settings.gradle"
fi

echo "🎉 Структура папок для '$MODULE_NAME' успешно создана!"
