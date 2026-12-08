# UML — жүйенің құрылымы

Нақты Java кодында негізгі `Main` класы бар; бөлек Student/Teacher Java кластары жоқ. Төменде қолданыстағы компоненттер және Main әдістері көрсетілген.

```mermaid
classDiagram
class Main {
  +main(String[] args) void
  -openDbConnection() Connection
  -queryList(Connection, String) List
  -getHtmlPage() String
  -openBrowser(String) void
}
class Spark
class Gson
class Connection
class PostgreSQL
Main ..> Spark : HTTP routes
Main ..> Gson : JSON
Main ..> Connection : JDBC
Connection ..> PostgreSQL : SQL
```

```mermaid
sequenceDiagram
actor User as Пайдаланушы
participant UI as Browser
participant Java as Main / Spark
participant DB as PostgreSQL
User->>UI: Баға қосу
UI->>Java: POST /api/add-grade
Java->>DB: PreparedStatement INSERT
DB->>DB: CHECK, FK, audit trigger
DB-->>Java: Нәтиже
Java-->>UI: JSON ok/error
UI-->>User: Журналды жаңарту
```
