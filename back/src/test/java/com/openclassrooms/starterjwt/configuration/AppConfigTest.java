package com.openclassrooms.starterjwt.configuration;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class AppConfigTest {

    private final ApplicationContextRunner contextRunner =
            new ApplicationContextRunner()
                    .withUserConfiguration(AppConfig.class);

    @Test
    void shouldCreatePropertySourcesPlaceholderConfigurer() {

        // Act
        PropertySourcesPlaceholderConfigurer configurer =
                AppConfig.propertySourcesPlaceholderConfigurer();

        // Assert
        assertNotNull(configurer);
    }

    @Test
    void shouldRegisterConfigurerOutsideTestProfile() {

        // Arrange & Act
        contextRunner
                .withPropertyValues("spring.profiles.active=dev")
                .run(context -> {

                    // Assert
                    assertThat(context)
                            .hasNotFailed()
                            .hasSingleBean(AppConfig.class)
                            .hasBean(
                                    "propertySourcesPlaceholderConfigurer"
                            );
                });
    }

    @Test
    void shouldDisableAppConfigWithTestProfile() {

        // Arrange & Act
        contextRunner
                .withPropertyValues("spring.profiles.active=test")
                .run(context -> {

                    // Assert
                    assertThat(context)
                            .hasNotFailed()
                            .doesNotHaveBean(AppConfig.class)
                            .doesNotHaveBean(
                                    "propertySourcesPlaceholderConfigurer"
                            );
                });
    }
}
