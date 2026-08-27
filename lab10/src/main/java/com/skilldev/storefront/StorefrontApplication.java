package com.skilldev.storefront;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * The entire Spring Boot application.
 *
 * Lesson 1 starts here and nowhere else. @SpringBootApplication is three
 * annotations in one - @Configuration, @ComponentScan and
 * @EnableAutoConfiguration - and it is the last of those that turns a bare main
 * method into an HTTP service: Boot sees spring-boot-starter-web on the
 * classpath and configures an embedded Tomcat, a DispatcherServlet and Jackson
 * without a line of XML.
 *
 * Contrast this with what the same service needed on an application server: a
 * WAR, a web.xml, a deployment step, and a running container to deploy into.
 * Here the deployable IS the JVM process, which is why Lesson 20 can ship it as
 * a single JAR or a container image with no server to install.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class StorefrontApplication {

    public static void main(String[] args) {
        SpringApplication.run(StorefrontApplication.class, args);
    }
}
