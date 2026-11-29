package org.example.config;

import org.example.service.RbacService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RbacBootstrapConfig {
  @Bean
  @ConditionalOnProperty(name = "wms.bootstrap.password")
  public ApplicationRunner initializeAdministrator(
      RbacService service, @Value("${wms.bootstrap.password}") String password) {
    return args -> service.initializeAdmin(password);
  }
}
