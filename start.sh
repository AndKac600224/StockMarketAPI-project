#!/bin/bash

if [ -z "$1" ]; then
    echo "BŁĄD: Musisz podać port!"
    echo "Użycie: ./start.sh <PORT>"
    echo "Przykład: ./start.sh 8080"
    exit 1
fi

export PORT=$1

echo "Uruchamianie Stock Market API na porcie $PORT..."
docker compose up --build
