package com.arnab.authentication.Authentication_Application_Backend.Config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
public class ProjectConfig {
    // Now we can inject ModelMapper in our project. We don't have to create its object everytime because we are specifying it here.
    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }
}
