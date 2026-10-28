# TicketFlow

Всё в ветке `master` (бэкенд + React-фронт).

## Запуск

```bash
docker compose up -d --build

cd frontend
npm install
npm run dev
```

- Gateway: http://localhost:8000  
- Eureka: http://localhost:8761  
- UI: http://localhost:5173 (API: `http://localhost:8000`)

При первом запуске `DemoDataSeeder` кладёт демо-концерты и места в Docker volume `postgres_ticket_data`.  
Данные остаются после рестарта (`docker compose down` volume не трогает).  
Сброс с нуля: `docker compose down -v`.

## Проверка в Postman (base URL: `http://localhost:8000`)

Header для защищённых запросов: `Authorization: Bearer <token>`.

### Auth / Users

1. **Register** — `POST /api/auth/register` (без токена)  
   ```json
   { "username": "demo", "email": "demo@test.com", "password": "demo1234" }
   ```

2. **Login** — `POST /api/auth/login` (без токена)  
   ```json
   { "email": "demo@test.com", "password": "demo1234" }
   ```
   Из ответа возьми `token` и `userId`.

3. **Профиль** — `GET /api/users/{userId}` (Bearer)

4. **Список пользователей** — `GET /api/users` (Bearer)

5. **Обновить себя** — `PATCH /api/users/{userId}` (Bearer, только свой `userId`)  
   ```json
   { "username": "demo2", "email": "demo2@test.com" }
   ```

6. **Удалить себя** — `DELETE /api/users/{userId}` (Bearer, только свой `userId`)

### Концерты / билеты / оплата

7. **Афиша** — `GET /api/concerts` (без токена)  
   Должны быть демо-концерты из сида.

8. **Концерт** — `GET /api/concerts/{id}` (без токена)

9. **Места** — `GET /api/concerts/{id}/seats` (без токена)  
   Возьми `id` свободного места (= `ticketId`).

10. **Резерв** — `POST /api/tickets/{ticketId}/reserve` (Bearer)

11. **Мои билеты** — `GET /api/tickets/mine` (Bearer)

12. **Билет** — `GET /api/tickets/{ticketId}` (Bearer)

13. **Отмена резерва** — `POST /api/tickets/{ticketId}/cancel` (Bearer)

14. **Оплата** — `POST /api/payments/process` (Bearer)  
    ```json
    { "ticketId": 1, "amount": 1500.00, "paymentMethod": "CARD" }
    ```

15. **История платежей** — `GET /api/payments/history` (Bearer)

16. **Платёж** — `GET /api/payments/{id}` (Bearer)

После оплаты снова `GET /api/tickets/{ticketId}` — жди `status: "PAID"` (Kafka, пару секунд).
