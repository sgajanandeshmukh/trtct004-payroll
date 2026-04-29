package com.trtct004.hrpayroll.payrollprocessing.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI workstreamPayrollOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("WorkStream Payroll API")
                        .version("2.0")
                        .description("REST API for the WorkStream Payroll Processing System."));
    }
}
