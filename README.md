# Mini Project: Automated API Testing Pipeline (Postman + Java Maven JUnit + Jenkins)

**Objective:** Automate API test execution and validation using exported Postman Collection & Environment files, Java/Maven/JUnit 5 automated test assertions, GitHub version control, and Jenkins CI/CD execution.

---

## Team Members

| Roll Number | Student Name |
|---|---|
| `150096724119` | Samarth Devadiga |
| `150096724120` | Kunal Rathee |
| `150096724125` | Manthan Bhosale |
| `150096724132` | Rohan Vashisht |
| `150096724136` | Rizwan Salmani |

---

## Project Structure

```
Mini_Project_API_Testing/
├── pom.xml                                            # Maven config (Java 21, JUnit 5, Gson)
├── Jenkinsfile                                        # Jenkins CI pipeline (checkout, validate, test, publish)
├── .gitignore
├── README.md
├── postman/
│   ├── Shop_API.postman_collection.json               # Exported Postman v2.1 collection (8 requests + pm.test scripts)
│   └── FakeStoreAPI.postman_environment.json          # Exported Postman environment (baseUrl, query params)
└── src/
    └── test/
        └── java/
            └── ShopApiTest.java                       # JUnit 5 automated API suite (reads Postman env JSON)
```

---

## Automated API Test Cases (FakeStoreAPI)

| # | Method | Endpoint | Validations & Assertions |
|---|---|---|---|
| 1 | `GET` | `/products` | Status `200`, latency `< 5000ms`, non-empty array, product schema fields |
| 2 | `GET` | `/products/1` | Status `200`, `id == 1`, non-blank `title`, `price > 0` |
| 3 | `GET` | `/products?limit=5` | Status `200`, array size strictly `5` |
| 4 | `GET` | `/products/category/electronics` | Status `200`, every returned item has `category == "electronics"` |
| 5 | `POST` | `/products` | Status `201 Created`, generated `id` present, title matches request |
| 6 | `PATCH` | `/products/7` | Status `200`, updated `price == 59.99` |
| 7 | `DELETE` | `/products/7` | Status `200`, deleted payload references `id == 7` |
| 8 | `GET` | `/carts/1` | Status `200`, `id == 1`, `userId` present, `products` is an array |

---

## Execution Commands

### Run Locally via Maven
```bash
mvn clean test
```

### Run via Jenkins Pipeline
1. Configure a Jenkins Pipeline job (`API-Testing-Pipeline`) using **Pipeline script from SCM**.
2. Point SCM to the GitHub repository (`*/main`) with Script Path `Jenkinsfile`.
3. Click **Build Now** to execute all stages and view JUnit test reports.
