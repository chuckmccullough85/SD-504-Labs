package com.skilldev.storefront.soap;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema;

/**
 * Wires Spring WS into the same application that serves the REST API.
 *
 * This is the fact Lesson 16 is built on: one Spring Boot process, one JVM, one
 * executable JAR, serving REST under /products and SOAP under /ws - both backed
 * by the same CatalogService. Interoperating with a SOAP consumer does not
 * require a second application, a second deployment or an application server.
 *
 * Two servlets now share the process. Spring MVC's DispatcherServlet keeps "/",
 * and MessageDispatcherServlet is mapped at /ws/* below. They never see each
 * other's traffic.
 *
 * One migration note, because every Spring WS tutorial online still gets it
 * wrong: this class extends NOTHING. The familiar `extends WsConfigurerAdapter`
 * was deprecated in Spring WS 4 and REMOVED in Spring WS 5, which is what Spring
 * Boot 4 brings in. Code copied from an older tutorial fails to compile with
 * "cannot find symbol: class WsConfigurerAdapter". Implement WsConfigurer if you
 * need its callbacks - and if, as here, you do not, implement nothing at all.
 */
@Configuration
@EnableWs
public class SoapConfig {

    /**
     * The SOAP entry point.
     *
     * setTransformWsdlLocations(true) rewrites the address in the published WSDL
     * to match the host the WSDL was fetched from. Without it the WSDL advertises
     * whatever hostname was baked in at build time, and a consumer who downloads
     * it from a test server ends up calling production.
     */
    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> messageDispatcherServlet(
            ApplicationContext applicationContext) {

        MessageDispatcherServlet servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(applicationContext);
        servlet.setTransformWsdlLocations(true);
        return new ServletRegistrationBean<>(servlet, "/ws/*");
    }

    /**
     * Publishes the WSDL at /ws/products.wsdl.
     *
     * The bean NAME is the URL: a bean called "products" is served as
     * products.wsdl. The WSDL itself is generated from the XSD at runtime, so the
     * schema stays the single source of truth - there is no second contract file
     * to keep in step with the first.
     */
    @Bean(name = "products")
    public DefaultWsdl11Definition productsWsdl(XsdSchema productsSchema) {
        DefaultWsdl11Definition wsdl = new DefaultWsdl11Definition();
        wsdl.setPortTypeName("ProductCatalogPort");
        wsdl.setLocationUri("/ws");
        wsdl.setTargetNamespace("http://ws.storefront.skilldev.com/");
        wsdl.setSchema(productsSchema);
        return wsdl;
    }

    @Bean
    public XsdSchema productsSchema() {
        return new SimpleXsdSchema(new ClassPathResource("xsd/products.xsd"));
    }
}
