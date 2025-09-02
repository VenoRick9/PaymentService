package by.baraznov.paymentservice.config;


import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.utility.DockerImageName;


@TestConfiguration
public class TestContainersConfig {
    @Container
    @ServiceConnection
    public static KafkaContainer kafka = new KafkaContainer(
            DockerImageName.parse("confluentinc/cp-kafka:7.3.0")
    );
    @Container
    public static MongoDBContainer mongoDB = new MongoDBContainer(
            DockerImageName.parse("mongo")
    );

    static {
        kafka.start();
        mongoDB.start();
        System.setProperty("spring.data.mongodb.uri", mongoDB.getReplicaSetUrl());
        System.setProperty("spring.kafka.bootstrap-servers", kafka.getBootstrapServers());
        System.setProperty("spring.kafka.consumer.bootstrap-servers", kafka.getBootstrapServers());
        System.setProperty("spring.kafka.producer.bootstrap-servers", kafka.getBootstrapServers());
    }

}
