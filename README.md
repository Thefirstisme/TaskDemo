TaskDemo/
├── pom.xml
├── AI_USAGE.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/ai/bookcatalog/
│   │   │       ├── BookCatalogApplication.java
│   │   │       ├── controller/
│   │   │       │   └── BookController.java
│   │   │       ├── service/
│   │   │       │   ├── BookService.java
│   │   │       │   └── impl/
│   │   │       │       └── BookServiceImpl.java
│   │   │       ├── repository/
│   │   │       │   ├── BookRepository.java
│   │   │       │   └── impl/
│   │   │       │       └── InMemoryBookRepository.java
│   │   │       ├── model/
│   │   │       │   └── Book.java
│   │   │       ├── dto/
│   │   │       │   ├── BookRequestDTO.java
│   │   │       │   └── BookResponseDTO.java
│   │   │       └── exception/
│   │   │           └── GlobalExceptionHandler.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       ├── java/
│       │   └── com/ai/bookcatalog/
│       │       ├── BookCatalogApplicationIntegrationTest.java
│       │       ├── controller/
│       │       │   └── BookControllerTest.java
│       │       ├── service/impl/
│       │       │   └── BookServiceImplTest.java
│       │       └── repository/impl/
│       │           └── InMemoryBookRepositoryTest.java
│       └── resources/
│           └── application-test.yml
└── README.md
