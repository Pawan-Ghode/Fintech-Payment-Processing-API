Fintech Payment Processing API



A backend payment processing system built using Java 17, Spring Boot, MySQL, and Apache Kafka.



Tech Stack



Java 17



Spring Boot 4.1.2



Spring Data JPA / Hibernate



MySQL 8.x



Apache Kafka



Maven



JUnit 5



Features



Create and retrieve payments



Payment lifecycle management



Idempotent payment creation



Payment attempt tracking and history



Retry failed payments



Kafka-based payment event publishing



Transactional Outbox Pattern



Idempotent Kafka event consumption



Consumer retry and Dead Letter Topic (DLT)



Payment event audit APIs



Centralized exception handling



Health monitoring using Spring Boot Actuator



Architecture Overview



Client sends payment requests through REST APIs.



Spring Boot validates and processes payment operations.



Payment data and outbox events are stored in MySQL.



Scheduled Outbox Processor publishes pending events to Kafka.



Kafka Consumer processes payment events.



Consumed events are stored in the audit table.



Duplicate events are skipped using unique event IDs.



Failed consumer messages are retried and eventually routed to the Dead Letter Topic.



Prerequisites



Java 17 or later



MySQL 8.x



Apache Kafka



Maven (or use the included Maven Wrapper)



Git



Database Configuration



Create the database in MySQL:



CREATE DATABASE fintech\_payment\_db;



Configure the following environment variables in PowerShell:



$env:DB\_URL = "jdbc:mysql://localhost:3306/fintech\_payment\_db"

$env:DB\_USERNAME = "your\_mysql\_username"

$env:DB\_PASSWORD = "your\_mysql\_password"



Replace the username and password with your local MySQL credentials. Never commit actual passwords to GitHub.



Kafka Configuration



The application expects Kafka at:



localhost:9092



Configured topics:



payment-events



payment-events-dlt



Start the Kafka broker before running the application.



Clone Repository



git clone https://github.com/Pawan-Ghode/Fintech-Payment-Processing-API.git

cd Fintech-Payment-Processing-API



Run the Application



Build and test:



.\\mvnw.cmd clean package



Start using Maven:



.\\mvnw.cmd spring-boot:run



Or run the generated JAR:



java -jar target/fintech-payment-processing-api-0.0.1-SNAPSHOT.jar



Application URL:



http://localhost:8080



Health endpoint:



http://localhost:8080/actuator/health



REST API Endpoints



Payment APIs



Method



Endpoint



Description



POST



/api/v1/payments



Create payment



GET



/api/v1/payments/{id}



Get payment by ID



GET



/api/v1/payments/reference/{paymentReference}



Get payment by reference



GET



/api/v1/payments/order/{orderReference}



Get payments by order



PATCH



/api/v1/payments/reference/{paymentReference}/status



Update payment status



GET



/api/v1/payments/reference/{paymentReference}/attempts



Get attempt history



POST



/api/v1/payments/reference/{paymentReference}/retry



Retry failed payment



Payment Event Audit APIs



Method



Endpoint



Description



GET



/api/v1/payment-events



Get all consumed events



GET



/api/v1/payment-events/{eventId}



Get event by ID



GET



/api/v1/payment-events/payment/{paymentReference}



Get events for a payment



Payment Lifecycle



CREATED

&#x20;  |

&#x20;  v

PROCESSING

&#x20;  |

&#x20;  +------> SUCCESS

&#x20;  |

&#x20;  +------> FAILED

&#x20;               |

&#x20;               v

&#x20;             RETRY

&#x20;               |

&#x20;               v

&#x20;           PROCESSING



CREATED ------> CANCELLED



A failed payment can be retried through the dedicated retry endpoint. Successful, failed, and cancelled payments cannot be changed through ordinary status transitions.



Database Tables



payments



payment\_attempts



outbox\_events



consumed\_payment\_events



Reliability Features



Idempotency



Uses the Idempotency-Key request header to prevent duplicate payment creation for repeated requests.



Transactional Outbox



Payment changes and corresponding outbox events are stored in the same database transaction. A scheduled processor publishes pending events to Kafka.



Idempotent Consumer



Consumed event IDs are stored with a unique database constraint to prevent duplicate event processing.



Retry and Dead Letter Topic



Kafka consumer failures are retried with a configured delay. Messages that exhaust retry attempts are routed to payment-events-dlt.



Testing



Run tests:



.\\mvnw.cmd test



Build the complete application:



.\\mvnw.cmd clean package



Project Status



Core payment processing, lifecycle management, retry handling, Kafka integration, transactional outbox, consumer deduplication, dead-letter handling, and event audit APIs have been implemented and verified locally.



This project is an educational backend implementation and is not yet a production-certified payment platform.



Developed as a Java Backend Development Project.
