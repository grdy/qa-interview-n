#!/usr/bin/env bash
# Прогон всех SQL-задачек: поднимаем схему в памяти и выполняем решения.
# Использование: bash sql/run.sh
set -euo pipefail
cd "$(dirname "$0")"

DB=$(mktemp /tmp/qa_prep_XXXX.db)
trap 'rm -f "$DB"' EXIT

sqlite3 "$DB" < schema.sql

echo "===== Схема загружена. Прогоняем задачи ====="
# -header -column для читаемого вывода; каждый SELECT печатает свою таблицу
sqlite3 -header -column "$DB" <<'EOF'
.read tasks_with_solutions.sql
EOF
echo "===== OK ====="
