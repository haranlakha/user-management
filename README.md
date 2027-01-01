# User Management

User Management application for a Library Management System, utilising [Spring Boot](https://spring.io/projects/spring-boot), [Hibernate](https://hibernate.org/orm/), [PostgreSQL](https://www.postgresql.org/) and a [React](https://react.dev/) + [Vite](https://vite.dev/) frontend.

## Features

- Sign in and create accounts from the Library Portal
- Separate **Standard User** (email) and **Admin** (username) roles
- Book catalogue API: logged-in users can view books, admins can add, edit and delete them
- Passwords hashed with BCrypt
- User name, email and age encrypted at rest with AES-256-GCM via a JPA `@Convert` attribute converter
- Session login, role-based access and CSRF protection with Spring Security
- Failed logins limited to 5 per account from one IP address, and 20 per IP address, every 15 minutes

## Prerequisites

- Java 21
- Maven
- PostgreSQL
- Node.js and npm (for the frontend)

## Setup

Two config files in `src/main/resources` hold secrets and are git-ignored. Create them from the committed examples, then fill in your own values:

```
cp src/main/resources/hibernate.cfg.xml.example src/main/resources/hibernate.cfg.xml
cp src/main/resources/postgresql.conf.example src/main/resources/postgresql.conf
```

Never commit the real files.

The hibernate.cfg.xml file is stored in the 'resources' folder:

<img width="346" height="41" alt="image" src="https://github.com/user-attachments/assets/75cf506e-1c75-4234-bc2e-1cbf430e1f87" />

Example XML file:

```
<!DOCTYPE hibernate-configuration PUBLIC
        "-//Hibernate/Hibernate Configuration DTD 3.0//EN"
        " http://www.hibernate.org/dtd/hibernate-configuration-3.0.dtd">

<hibernate-configuration>
    <session-factory>
        <property name="hibernate.connection.driver_class">org.postgresql.Driver</property>
        <property name="hibernate.connection.url">jdbc:postgresql://localhost:5432/db_name</property>
        <property name="hibernate.connection.username">username</property>
        <property name="hibernate.connection.password">password</property>
        <property name="hibernate.hbm2ddl.auto">update</property>
        <property name="hibernate.show_sql">true</property>
        <mapping class="org.example.entity.User" />
        <mapping class="org.example.entity.Admin" />
        <mapping class="org.example.entity.Book" />
    </session-factory>
</hibernate-configuration>
```

The postgresql.conf file contains the secret used to encrypt user details, and the default admin account. Use your own random values; the salt must be hex-encoded (e.g. 16 hex characters):

```
encryption.password=any-long-secret-phrase
encryption.salt=5c0744940b5c369b
admin.username=admin
admin.password=change-me
```

The admin account is created on the first admin login if no admin exists yet. Admin accounts can't be created through registration.

Install the frontend dependencies:

```
cd frontend
npm install
```


## Installation

```
git clone https://github.com/haranlakha/user-management.git
```

## Compile code

Build the backend with Maven from the project root:

```
mvn clean compile
```

Or build it in your favourite IDE e.g. [IntelliJ IDEA](https://www.jetbrains.com/idea/) (Build > Build Project).

## Run tests

```
mvn test
```

The tests use a temporary in-memory [H2](https://www.h2database.com/) database, configured in `src/test/resources/hibernate.cfg.xml`, so they don't need PostgreSQL or touch its data. `Table "BOOK" not found` errors in the output are expected: one test hides the table to check that database errors are reported.

## Run code

Run `org.example.Application` from your IDE, with the project root as the working directory.

This starts:

- the Spring Boot backend on [http://localhost:8080](http://localhost:8080)
- the React frontend dev server (`npm run dev` in the `frontend` folder) on [http://localhost:3000](http://localhost:3000), unless it is already running

The frontend server is stopped automatically when the application shuts down. To run the frontend on its own instead:

```
cd frontend
npm run dev
```

Open [http://localhost:3000](http://localhost:3000) to reach the Library Portal login page:

<img width="464" height="582" alt="image" src="https://github.com/user-attachments/assets/ca349f06-7952-4995-9220-b0216c2ad3fc" />

## API

| Method | Path | Access |
|---|---|---|
| `GET` | `/api/auth/csrf` | Anyone |
| `POST` | `/api/auth/register` | Anyone |
| `POST` | `/api/auth/login` | Anyone |
| `GET` | `/api/auth/me` | Logged in |
| `POST` | `/api/auth/logout` | Anyone |
| `GET` | `/api/users` | Admin |
| `POST` | `/api/users` | Admin |
| `PUT` | `/api/users/{id}` | Admin, or the user themselves |
| `DELETE` | `/api/users/{id}` | Admin |
| `GET` | `/api/books` | Logged in |
| `POST` | `/api/books` | Admin |
| `PUT` | `/api/books/{id}` | Admin |
| `DELETE` | `/api/books/{id}` | Admin |

`POST`, `PUT` and `DELETE` requests need a CSRF token. Call `GET /api/auth/csrf` first, then send the value of the `XSRF-TOKEN` cookie in an `X-XSRF-TOKEN` header.

Common error responses:

| Status | Meaning |
|---|---|
| `401` | Not logged in, or wrong login details |
| `403` | Not allowed for this role, or the CSRF token is missing or wrong |
| `404` | The book doesn't exist |
| `429` | Too many failed logins; the `Retry-After` header says how many seconds to wait |

Example book:

```json
{
  "title": "Example Book",
  "author": "Example Author",
  "publisher": "Example Press",
  "isbn": "9780306406157",
  "pages": 200,
  "price": 9.99,
  "year": 2024
}
```



## Visualiser

[![Architecture diagram of haranlakha/user-management](https://gitdiagram.com/haranlakha/user-management/diagram.png)](https://gitdiagram.com/haranlakha/user-management?utm_source=readme&utm_medium=picture)


<img width="4753" height="7401" alt="diagram" src="https://github.com/user-attachments/assets/3e02b536-71f6-47c0-b2af-337b34a977ac" />





