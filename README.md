# 🧪 JSONPlaceholder API Automation — RestAssured + TestNG

[![Java](https://img.shields.io/badge/Java-11+-orange?logo=openjdk)](https://openjdk.org/)
[![Maven](https://img.shields.io/badge/Maven-3.8+-blue?logo=apachemaven)](https://maven.apache.org/)
[![RestAssured](https://img.shields.io/badge/RestAssured-5.4.0-green)](https://rest-assured.io/)
[![TestNG](https://img.shields.io/badge/TestNG-7.9.0-red)](https://testng.org/)
[![Allure](https://img.shields.io/badge/Allure-2.25.0-yellow)](https://allurereport.org/)

A production-grade API test automation framework for [JSONPlaceholder](https://jsonplaceholder.typicode.com) — the free fake REST API for testing and prototyping.

---

## 📁 Project Structure

```
jsonplaceholder-restassured/
├── pom.xml                                    # Maven dependencies & plugins
├── README.md
├── .gitignore
└── src/
    ├── main/java/com/api/
    │   ├── config/
    │   │   └── ConfigReader.java              # Singleton config properties loader
    │   ├── constants/
    │   │   └── ApiConstants.java              # Endpoints, status codes, keys
    │   ├── models/
    │   │   ├── Post.java                      # POJO — Post resource
    │   │   ├── Comment.java                   # POJO — Comment resource
    │   │   ├── Album.java                     # POJO — Album resource
    │   │   ├── Todo.java                      # POJO — Todo resource
    │   │   └── User.java                      # POJO — User (with nested Address & Company)
    │   └── utils/
    │       └── RequestSpecificationUtil.java  # Shared request/response specs
    └── test/
        ├── java/com/api/tests/
        │   ├── BaseTest.java                  # Suite setup & teardown
        │   ├── PostsTest.java                 # /posts CRUD + nested /comments
        │   ├── CommentsTest.java              # /comments CRUD + email validation
        │   ├── AlbumsTest.java                # /albums CRUD + nested /photos
        │   ├── TodosTest.java                 # /todos CRUD + completion filters
        │   └── UsersTest.java                 # /users CRUD + nested resources
        └── resources/
            ├── testng.xml                     # TestNG suite (all / smoke / regression)
            ├── config.properties              # Base URL, timeouts, log flags
            └── log4j2.xml                     # Log4j2 console + rolling file config
```

---

## 🛠️ Tech Stack

| Tool | Version | Purpose |
|------|---------|---------|
| Java | 11+ | Language |
| Maven | 3.8+ | Build & dependency management |
| RestAssured | 5.4.0 | API testing DSL |
| TestNG | 7.9.0 | Test runner & grouping |
| Allure | 2.25.0 | Rich HTML reporting |
| Jackson | 2.16.1 | JSON serialisation / deserialisation |
| Lombok | 1.18.30 | Boilerplate reduction (Builder, Data, etc.) |
| AssertJ | 3.25.1 | Fluent assertions |
| Log4j2 | 2.22.1 | Structured logging (console + file) |

---

## 🚀 Getting Started

### Prerequisites

- **Java 11+** — [Download](https://adoptium.net/)
- **Maven 3.8+** — [Download](https://maven.apache.org/download.cgi)
- Internet connection (tests call `jsonplaceholder.typicode.com`)

### Clone & Run

```bash
# Clone the repo
git clone https://github.com/<your-username>/jsonplaceholder-restassured.git
cd jsonplaceholder-restassured

# Run ALL tests
mvn clean test

# Run SMOKE tests only
mvn clean test -Dgroups=smoke

# Run REGRESSION tests only
mvn clean test -Dgroups=regression

# Run a single test class
mvn clean test -Dtest=PostsTest

# Run a specific test method
mvn clean test -Dtest=PostsTest#testCreatePost
```

---

## 📊 Allure Report

```bash
# Generate and open Allure report after tests
mvn allure:serve

# Or generate the report files
mvn allure:report
# Then open: target/site/allure-maven-plugin/index.html
```

---

## 🔧 Configuration

Edit `src/test/resources/config.properties` to customise behaviour:

```properties
base.url=https://jsonplaceholder.typicode.com
connection.timeout=10000
read.timeout=10000
log.request=true
log.response=true
log.level=INFO
```

You can also override any property at runtime via system properties:

```bash
mvn clean test -Dbase.url=https://jsonplaceholder.typicode.com -Dlog.request=false
```

---

## 🧪 Test Coverage

### Endpoints Covered

| Endpoint | GET All | GET by ID | POST | PUT | PATCH | DELETE | Filter | Nested |
|----------|:-------:|:---------:|:----:|:---:|:-----:|:------:|:------:|:------:|
| `/posts` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ userId | ✅ /comments |
| `/comments` | ✅ | ✅ | ✅ | ✅ | — | ✅ | ✅ postId | — |
| `/albums` | ✅ | ✅ | ✅ | ✅ | — | ✅ | ✅ userId | ✅ /photos |
| `/todos` | ✅ | ✅ | ✅ | — | ✅ | ✅ | ✅ completed | — |
| `/users` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ username | ✅ /posts, /todos |

### Test Groups

| Group | Description |
|-------|-------------|
| `smoke` | Critical happy-path tests — run on every commit |
| `regression` | Full CRUD + edge cases |
| `performance` | Response time validations |

---

## 📝 Test Scenarios (Sample)

### PostsTest
- `testGetAllPosts` — 100 posts returned, all fields non-null
- `testGetPostById` — Correct fields for ID=1
- `testGetPostByInvalidId` — 404 for ID=9999
- `testGetPostsByUserId` — Filter works, all returned posts belong to user
- `testCreatePost` — 201 status, ID auto-assigned, echoed fields match
- `testUpdatePostWithPut` — 200 status, title & body updated
- `testPatchPost` — 200 status, only patched field changes
- `testDeletePost` — 200 status
- `testGetCommentsForPost` — Nested route returns comments with emails
- `testResponseTime` — GET /posts responds under 3000ms

### UsersTest (highlights)
- `testGetUserByUsername` — Query param filter `?username=Bret`
- `testUserNestedObjects` — All users have valid `address` + `company` objects
- `testGetPostsForUser` — Nested route `/users/1/posts`
- `testGetTodosForUser` — Nested route `/users/1/todos`

---

## 📋 Logs

Logs are written to:
- **Console** — coloured output with timestamp, level, and class
- **File** — `logs/api-tests.log` (rolling, 10MB, 10 backups)

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/add-photos-tests`)
3. Commit your changes (`git commit -m 'Add Photos endpoint tests'`)
4. Push to the branch (`git push origin feature/add-photos-tests`)
5. Open a Pull Request

---

## 📜 License

This project is licensed under the [MIT License](LICENSE).

---

> Built with ❤️ using RestAssured + TestNG + Allure
