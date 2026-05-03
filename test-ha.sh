#!/bin/bash


echo "Startup. Adding stock to the bank..."
curl -s -X POST http://localhost:8080/stock -H "Content-Type: application/json"
echo " Stocks were added to the bank."

echo ""
echo "STEP 1: Making right purchase (Marc is buying Apple)..."
RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" -X POST http://localhost:8080/wallets/Jan/stocks/Apple -H "Content-Type: application/json" -d '{"type": "buy"}')
echo "Received code: $RESPONSE (Code 200 was expected)"

echo ""
echo "STEP 2: Sending request /chaos to Nginx. (Killing one instance)"
curl -s -X POST http://localhost:8080/chaos
echo " Sent. Waiting 1 sec for instance's death..."
sleep 1

echo ""
echo "STEP 3: making another purchase immediately - Nginx should send it to another instance"
RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" -X POST http://localhost:8080/wallets/Jan/stocks/Apple -H "Content-Type: application/json" -d '{"type": "buy"}')
echo "Received code after crash: $RESPONSE"

if [ "$RESPONSE" -eq 200 ]; then
  echo "TEST PASSED. Nginx correctly moved action to another instance (High Availability)"
else
  echo "TEST FAILED. App is dead."
fi
